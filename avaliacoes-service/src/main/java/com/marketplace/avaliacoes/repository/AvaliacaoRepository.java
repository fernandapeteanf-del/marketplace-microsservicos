package com.marketplace.avaliacoes.repository;

import com.marketplace.avaliacoes.domain.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    /** Regra: um atendimento só pode ser avaliado uma vez. */
    boolean existsByAgendamentoId(Long agendamentoId);

    /** Base do cálculo da nota média do profissional. */
    List<Avaliacao> findByProfissionalId(Long profissionalId);
}
