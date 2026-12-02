package com.marketplace.profissionais.repository;

import com.marketplace.profissionais.domain.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProfissionalRepository
        extends JpaRepository<Profissional, Long>, JpaSpecificationExecutor<Profissional> {

    boolean existsByUsuarioId(Long usuarioId);
}
