package com.marketplace.profissionais.service;

import com.marketplace.profissionais.domain.Profissional;
import com.marketplace.profissionais.dto.BuscaFiltro;
import com.marketplace.profissionais.dto.NotaMediaRequest;
import com.marketplace.profissionais.dto.ProfissionalRequest;
import com.marketplace.profissionais.dto.ProfissionalResponse;
import com.marketplace.profissionais.exception.ConflitoException;
import com.marketplace.profissionais.exception.NaoEncontradoException;
import com.marketplace.profissionais.exception.RegraDeNegocioException;
import com.marketplace.profissionais.exception.ValidacaoException;
import com.marketplace.profissionais.repository.ProfissionalRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class ProfissionalService {

    private static final BigDecimal NOTA_MAXIMA = BigDecimal.valueOf(5);

    private final ProfissionalRepository repository;

    public ProfissionalService(ProfissionalRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProfissionalResponse criar(ProfissionalRequest req) {
        validarCoordenadas(req.latitude(), req.longitude());
        Set<String> especialidades = normalizarEspecialidades(req.especialidades());

        if (repository.existsByUsuarioId(req.usuarioId())) {
            throw new ConflitoException("Já existe um perfil profissional para o usuário " + req.usuarioId());
        }

        Profissional p = new Profissional();
        p.setUsuarioId(req.usuarioId());
        p.atualizarDados(req.nome().trim(), especialidades, req.precoMedio(), req.cidade().trim(),
                req.latitude(), req.longitude(), req.ativo() == null || req.ativo());
        return ProfissionalResponse.from(repository.save(p), null);
    }

    @Transactional(readOnly = true)
    public ProfissionalResponse buscarPorId(Long id) {
        return ProfissionalResponse.from(obter(id), null);
    }

    @Transactional
    public ProfissionalResponse atualizar(Long id, ProfissionalRequest req) {
        Profissional p = obter(id);

        if (!p.getUsuarioId().equals(req.usuarioId())) {
            throw new RegraDeNegocioException("Não é permitido trocar o usuário dono do perfil profissional");
        }
        validarCoordenadas(req.latitude(), req.longitude());
        Set<String> especialidades = normalizarEspecialidades(req.especialidades());

        boolean ativo = req.ativo() != null ? req.ativo() : p.isAtivo();
        p.atualizarDados(req.nome().trim(), especialidades, req.precoMedio(), req.cidade().trim(),
                req.latitude(), req.longitude(), ativo);
        return ProfissionalResponse.from(repository.save(p), null);
    }

    @Transactional
    public ProfissionalResponse atualizarNotaMedia(Long id, NotaMediaRequest req) {
        Profissional p = obter(id);
        p.atualizarNotaMedia(req.notaMedia(), req.totalAvaliacoes());
        return ProfissionalResponse.from(repository.save(p), null);
    }

    /**
     * Busca profissionais ATIVOS. Cidade, preço máximo e nota mínima são filtrados no banco;
     * especialidade e raio (distância) são aplicados em memória. Ordenação: com origem (lat/lng),
     * do mais próximo ao mais distante; sem origem, maior nota primeiro e, no empate, menor preço.
     */
    @Transactional(readOnly = true)
    public List<ProfissionalResponse> buscar(BuscaFiltro f) {
        validarFiltro(f);

        Specification<Profissional> spec = (root, q, cb) -> cb.isTrue(root.get("ativo"));
        if (temTexto(f.cidade())) {
            String cidade = f.cidade().trim().toLowerCase();
            spec = spec.and((root, q, cb) -> cb.equal(cb.lower(root.<String>get("cidade")), cidade));
        }
        if (f.precoMax() != null) {
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("precoMedio"), f.precoMax()));
        }
        if (f.notaMin() != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("notaMedia"), f.notaMin()));
        }

        boolean comOrigem = f.lat() != null && f.lng() != null;

        Comparator<ProfissionalResponse> porNota = Comparator
                .comparing(ProfissionalResponse::notaMedia, Comparator.<BigDecimal>reverseOrder())
                .thenComparing(ProfissionalResponse::precoMedio);
        Comparator<ProfissionalResponse> ordem = comOrigem
                ? Comparator.comparing(ProfissionalResponse::distanciaKm,
                        Comparator.nullsLast(Comparator.<Double>naturalOrder())).thenComparing(porNota)
                : porNota;

        return repository.findAll(spec).stream()
                .filter(p -> !temTexto(f.especialidade()) || possuiEspecialidade(p, f.especialidade()))
                .map(p -> ProfissionalResponse.from(p, comOrigem ? distancia(p, f) : null))
                .filter(r -> f.raioKm() == null || (r.distanciaKm() != null && r.distanciaKm() <= f.raioKm()))
                .sorted(ordem)
                .toList();
    }

    // ---------- regras auxiliares ----------

    private Profissional obter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Profissional " + id + " não encontrado"));
    }

    private static boolean temTexto(String s) {
        return s != null && !s.isBlank();
    }

    private static boolean possuiEspecialidade(Profissional p, String especialidade) {
        String alvo = especialidade.trim();
        return p.getEspecialidades().stream().anyMatch(e -> e.equalsIgnoreCase(alvo));
    }

    private static Double distancia(Profissional p, BuscaFiltro f) {
        if (p.getLatitude() == null || p.getLongitude() == null) {
            return null;
        }
        return DistanciaCalculator.haversineKm(f.lat(), f.lng(), p.getLatitude(), p.getLongitude());
    }

    /** Regra: especialidades sem espaços extras e sem itens vazios; ao menos uma é obrigatória. */
    static Set<String> normalizarEspecialidades(Set<String> entrada) {
        Set<String> resultado = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (entrada != null) {
            entrada.stream().filter(e -> e != null && !e.isBlank()).map(String::trim).forEach(resultado::add);
        }
        if (resultado.isEmpty()) {
            throw new ValidacaoException("Informe ao menos uma especialidade");
        }
        return resultado;
    }

    /** Regra: latitude e longitude são informadas juntas ou nenhuma delas. */
    static void validarCoordenadas(Double lat, Double lng) {
        if ((lat == null) != (lng == null)) {
            throw new ValidacaoException("Latitude e longitude devem ser informadas juntas");
        }
    }

    static void validarFiltro(BuscaFiltro f) {
        if (f.precoMax() != null && f.precoMax().signum() <= 0) {
            throw new ValidacaoException("precoMax deve ser maior que zero");
        }
        if (f.notaMin() != null && (f.notaMin().signum() < 0 || f.notaMin().compareTo(NOTA_MAXIMA) > 0)) {
            throw new ValidacaoException("notaMin deve estar entre 0 e 5");
        }
        if ((f.lat() == null) != (f.lng() == null)) {
            throw new ValidacaoException("lat e lng devem ser informados juntos");
        }
        if (f.lat() != null && (f.lat() < -90 || f.lat() > 90 || f.lng() < -180 || f.lng() > 180)) {
            throw new ValidacaoException("Coordenadas fora do intervalo válido");
        }
        if (f.raioKm() != null) {
            if (f.raioKm() <= 0) {
                throw new ValidacaoException("raioKm deve ser maior que zero");
            }
            if (f.lat() == null) {
                throw new ValidacaoException("raioKm exige lat e lng");
            }
        }
    }
}
