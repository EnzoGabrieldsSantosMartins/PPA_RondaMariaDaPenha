package com.example.PPA_MDP.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.model.Agente;
import com.example.PPA_MDP.service.AgenteService;

@RestController
@RequestMapping("/agentes")
public class AgenteController {

    @Autowired
    private AgenteService agenteService;

    @GetMapping
    public List<Agente> listar() {
        return agenteService.buscarTodos();
    }

    @GetMapping("/{id}")
    public Agente buscarPorId(@PathVariable Long id) {
        return agenteService.buscarPorId(id);
    }

    @GetMapping("/matricula/{matricula}")
    public Agente buscarPorMatricula(@PathVariable String matricula) {
        return agenteService.buscarPorMatricula(matricula);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agente salvar(@Valid @RequestBody Agente agente) {
        return agenteService.salvar(agente);
    }

    @PutMapping("/{id}")
    public Agente atualizar(@PathVariable Long id, @Valid @RequestBody Agente agente) {
        return agenteService.atualizar(id, agente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        agenteService.excluir(id);
    }
}
