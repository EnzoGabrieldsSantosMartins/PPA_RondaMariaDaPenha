package com.example.PPA_MDP.controller;

import com.example.PPA_MDP.dto.Coordenadas;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.model.Ronda;
import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.service.RondaService;

@RestController
@RequestMapping("/rondas")
public class RondaController {

    @Autowired
    private RondaService rondaService;

    @GetMapping
    public List<Ronda> listar() {
        return rondaService.buscarTodos();
    }

    @GetMapping("/{id}")
    public Ronda buscarPorId(@PathVariable Long id) {
        return rondaService.buscarPorId(id);
    }

    @GetMapping("/vitima/{vitimaId}")
    public List<Ronda> porVitima(@PathVariable Long vitimaId) {
        return rondaService.buscarPorVitima(vitimaId);
    }

    @GetMapping("/agente/{agenteId}")
    public List<Ronda> porAgente(@PathVariable Long agenteId) {
        return rondaService.buscarPorAgente(agenteId);
    }

    // GET /rondas/periodo?inicio=2026-11-01T00:00:00&fim=2026-11-30T23:59:59
    @GetMapping("/periodo")
    public List<Ronda> porPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return rondaService.buscarPorPeriodo(inicio, fim);
    }

    @GetMapping("/visitas-preventivas")
    public List<Ronda> visitasPreventivas() {
        return rondaService.visitasPreventivasAgendadas();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ronda salvar(@Valid @RequestBody Ronda ronda) {
        return rondaService.salvar(ronda);
    }

    @PutMapping("/{id}")
    public Ronda atualizar(@PathVariable Long id, @Valid @RequestBody Ronda ronda) {
        return rondaService.atualizar(id, ronda);
    }

    // PATCH /rondas/1/situacao?valor=CONCLUIDA
    @PatchMapping("/{id}/situacao")
    public Ronda atualizarSituacao(@PathVariable Long id, @RequestParam("valor") SituacaoRonda valor) {
        return rondaService.atualizarSituacao(id, valor);
    }

    @PatchMapping("/{id}/localizacao")
    public Ronda localizar(@PathVariable Long id, @Valid @RequestBody Coordenadas ponto) {
        return rondaService.atualizarLocalizacao(id, ponto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        rondaService.excluir(id);
    }
}
