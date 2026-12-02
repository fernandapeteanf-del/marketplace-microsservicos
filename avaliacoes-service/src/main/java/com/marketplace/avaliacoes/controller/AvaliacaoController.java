package com.marketplace.avaliacoes.controller;

import com.marketplace.avaliacoes.dto.AvaliacaoRequest;
import com.marketplace.avaliacoes.dto.AvaliacaoResponse;
import com.marketplace.avaliacoes.dto.MediaResponse;
import com.marketplace.avaliacoes.service.AvaliacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @PostMapping("/avaliacoes")
    public ResponseEntity<AvaliacaoResponse> criar(@Valid @RequestBody AvaliacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
    }

    @GetMapping("/avaliacoes/media")
    public MediaResponse mediaPorParametro(@RequestParam Long profissionalId) {
        return service.media(profissionalId);
    }

    @GetMapping("/profissionais/{profissionalId}/media")
    public MediaResponse mediaPorProfissional(@PathVariable Long profissionalId) {
        return service.media(profissionalId);
    }
}
