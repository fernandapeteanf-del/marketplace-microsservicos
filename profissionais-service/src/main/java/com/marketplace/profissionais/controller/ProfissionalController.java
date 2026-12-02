package com.marketplace.profissionais.controller;

import com.marketplace.profissionais.dto.BuscaFiltro;
import com.marketplace.profissionais.dto.NotaMediaRequest;
import com.marketplace.profissionais.dto.ProfissionalRequest;
import com.marketplace.profissionais.dto.ProfissionalResponse;
import com.marketplace.profissionais.service.ProfissionalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {

    private final ProfissionalService service;

    public ProfissionalController(ProfissionalService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProfissionalResponse> criar(@Valid @RequestBody ProfissionalRequest request) {
        ProfissionalResponse criado = service.criar(request);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    public List<ProfissionalResponse> buscar(
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) String especialidade,
            @RequestParam(required = false) BigDecimal precoMax,
            @RequestParam(required = false) BigDecimal notaMin,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double raioKm) {
        return service.buscar(new BuscaFiltro(cidade, especialidade, precoMax, notaMin, lat, lng, raioKm));
    }

    @GetMapping("/{id}")
    public ProfissionalResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ProfissionalResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProfissionalRequest request) {
        return service.atualizar(id, request);
    }

    /** Endpoint de uso interno: o serviço de Avaliações sincroniza a cópia da nota média. */
    @PatchMapping("/{id}/nota-media")
    public ProfissionalResponse atualizarNotaMedia(@PathVariable Long id,
                                                   @Valid @RequestBody NotaMediaRequest request) {
        return service.atualizarNotaMedia(id, request);
    }
}
