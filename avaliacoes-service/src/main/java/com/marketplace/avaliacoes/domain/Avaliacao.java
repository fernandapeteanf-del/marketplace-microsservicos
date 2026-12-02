package com.marketplace.avaliacoes.domain;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Avaliação pública de um atendimento concluído. Agendamento, profissional e cliente são
 * referenciados apenas por ID lógico (os dados pertencem a outros serviços).
 */
@Entity
@Table(name = "avaliacoes",
        uniqueConstraints = @UniqueConstraint(name = "uk_avaliacoes_agendamento", columnNames = "agendamento_id"),
        indexes = @Index(name = "idx_avaliacoes_profissional", columnList = "profissional_id"))
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agendamento_id", nullable = false)
    private Long agendamentoId;

    @Column(name = "profissional_id", nullable = false)
    private Long profissionalId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    /** Nota de 1 a 5 (regra validada no serviço). */
    @Column(nullable = false)
    private int nota;

    @Column(length = 1000)
    private String comentario;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @PrePersist
    void aoCriar() {
        this.criadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Long getAgendamentoId() { return agendamentoId; }
    public void setAgendamentoId(Long agendamentoId) { this.agendamentoId = agendamentoId; }
    public Long getProfissionalId() { return profissionalId; }
    public void setProfissionalId(Long profissionalId) { this.profissionalId = profissionalId; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public int getNota() { return nota; }
    public void setNota(int nota) { this.nota = nota; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public Instant getCriadoEm() { return criadoEm; }
}
