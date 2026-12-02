package com.marketplace.agendamentos.controller;

import com.marketplace.agendamentos.dto.AgendamentoRequest;
import com.marketplace.agendamentos.dto.AgendamentoResponse;
import com.marketplace.agendamentos.dto.StatusRequest;
import com.marketplace.agendamentos.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping("/agendamentos")
    public ResponseEntity<AgendamentoResponse> criar(@Valid @RequestBody AgendamentoRequest request) {
        AgendamentoResponse criado = service.criar(request);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping("/agendamentos/{id}")
    public AgendamentoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/agendamentos/{id}/status")
    public AgendamentoResponse atualizarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return service.atualizarStatus(id, request.status());
    }

    @DeleteMapping("/agendamentos/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        service.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profissionais/{profissionalId}/historico")
    public List<AgendamentoResponse> historico(@PathVariable Long profissionalId) {
        return service.historicoDoProfissional(profissionalId);
    }
}
