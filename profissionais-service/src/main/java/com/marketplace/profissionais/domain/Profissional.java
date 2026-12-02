package com.marketplace.profissionais.domain;

import com.marketplace.profissionais.exception.ValidacaoException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Perfil profissional. Dono exclusivo destes dados: nenhum outro serviço acessa esta tabela.
 * O vínculo com o serviço de Usuários é apenas o identificador lógico (usuario_id), sem chave estrangeira.
 */
@Entity
@Table(name = "profissionais",
        uniqueConstraints = @UniqueConstraint(name = "uk_profissionais_usuario", columnNames = "usuario_id"),
        indexes = {
                @Index(name = "idx_profissionais_cidade", columnList = "cidade"),
                @Index(name = "idx_profissionais_nota", columnList = "nota_media")
        })
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 120)
    private String nome;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profissional_especialidades",
            joinColumns = @JoinColumn(name = "profissional_id"))
    @Column(name = "especialidade", nullable = false, length = 60)
    private Set<String> especialidades = new HashSet<>();

    @Column(name = "preco_medio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoMedio;

    @Column(nullable = false, length = 80)
    private String cidade;

    private Double latitude;

    private Double longitude;

    /** Cópia da nota média mantida pelo serviço de Avaliações; existe só para otimizar filtros de busca. */
    @Column(name = "nota_media", nullable = false, precision = 3, scale = 2)
    private BigDecimal notaMedia = BigDecimal.ZERO.setScale(2);

    @Column(name = "total_avaliacoes", nullable = false)
    private int totalAvaliacoes = 0;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @PrePersist
    void aoCriar() {
        Instant agora = Instant.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = Instant.now();
    }

    public void atualizarDados(String nome, Set<String> especialidades, BigDecimal precoMedio,
                               String cidade, Double latitude, Double longitude, boolean ativo) {
        this.nome = nome;
        this.especialidades = new HashSet<>(especialidades);
        this.precoMedio = precoMedio.setScale(2, RoundingMode.HALF_UP);
        this.cidade = cidade;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ativo = ativo;
    }

    /** Regra: a nota média deve estar entre 0 e 5 e o total de avaliações não pode ser negativo. */
    public void atualizarNotaMedia(BigDecimal nota, int totalAvaliacoes) {
        if (nota == null || nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw new ValidacaoException("A nota média deve estar entre 0 e 5");
        }
        if (totalAvaliacoes < 0) {
            throw new ValidacaoException("O total de avaliações não pode ser negativo");
        }
        this.notaMedia = nota.setScale(2, RoundingMode.HALF_UP);
        this.totalAvaliacoes = totalAvaliacoes;
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getNome() { return nome; }
    public Set<String> getEspecialidades() { return especialidades; }
    public BigDecimal getPrecoMedio() { return precoMedio; }
    public String getCidade() { return cidade; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public BigDecimal getNotaMedia() { return notaMedia; }
    public int getTotalAvaliacoes() { return totalAvaliacoes; }
    public boolean isAtivo() { return ativo; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
}
