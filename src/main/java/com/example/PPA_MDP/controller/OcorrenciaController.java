package com.example.PPA_MDP.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.model.Ocorrencia;
import com.example.PPA_MDP.service.OcorrenciaService;

@RestController
@RequestMapping("/ocorrencias")
public class OcorrenciaController {

    @Autowired
    private OcorrenciaService ocorrenciaService;

    @GetMapping
    public List<Ocorrencia> listar() {
        return ocorrenciaService.buscarTodos();
    }

    @GetMapping("/{id}")
    public Ocorrencia buscarPorId(@PathVariable Long id) {
        return ocorrenciaService.buscarPorId(id);
    }

    @GetMapping("/ronda/{rondaId}")
    public List<Ocorrencia> porRonda(@PathVariable Long rondaId) {
        return ocorrenciaService.buscarPorRonda(rondaId);
    }

    @GetMapping("/vitima/{vitimaId}")
    public List<Ocorrencia> porVitima(@PathVariable Long vitimaId) {
        return ocorrenciaService.buscarPorVitima(vitimaId);
    }

    // POST /ocorrencias?medidaProtetivaId=1  (o parâmetro só é obrigatório
    // quando o tipo é DESCUMPRIMENTO_MEDIDA)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ocorrencia registrar(@Valid @RequestBody Ocorrencia ocorrencia,
                                @RequestParam(required = false) Long medidaProtetivaId) {
        return ocorrenciaService.registrar(ocorrencia, medidaProtetivaId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        ocorrenciaService.excluir(id);
    }
}
