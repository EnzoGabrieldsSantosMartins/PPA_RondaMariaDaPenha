package com.example.PPA_MDP.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.example.PPA_MDP.dto.RelatorioAgenteDTO;
import com.example.PPA_MDP.dto.RelatorioOcorrenciasDTO;
import com.example.PPA_MDP.service.RelatorioService;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    @Autowired
    private RelatorioService relatorioService;

    // GET /relatorios/ocorrencias?inicio=2026-11-01&fim=2026-11-30
    @GetMapping("/ocorrencias")
    public RelatorioOcorrenciasDTO ocorrencias(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return relatorioService.ocorrencias(inicio, fim);
    }

    // GET /relatorios/agentes?inicio=2026-11-01&fim=2026-11-30
    @GetMapping("/agentes")
    public List<RelatorioAgenteDTO> agentes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return relatorioService.todosAgentes(inicio, fim);
    }

    // GET /relatorios/agentes/1?inicio=2026-11-01&fim=2026-11-30
    @GetMapping("/agentes/{agenteId}")
    public RelatorioAgenteDTO agente(
            @PathVariable Long agenteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return relatorioService.agente(agenteId, inicio, fim);
    }
}
