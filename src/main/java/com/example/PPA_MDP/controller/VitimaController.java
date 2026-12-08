package com.example.PPA_MDP.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.model.Vitima;
import com.example.PPA_MDP.service.VitimaService;

@RestController
@RequestMapping("/vitimas")
public class VitimaController {

    @Autowired
    private VitimaService vitimaService;

    @GetMapping
    public List<Vitima> listar() {
        return vitimaService.buscarTodos();
    }

    @GetMapping("/{id}")
    public Vitima buscarPorId(@PathVariable Long id) {
        return vitimaService.buscarPorId(id);
    }

    // GET /vitimas/busca?nome=ana
    @GetMapping("/busca")
    public List<Vitima> buscarPorNome(@RequestParam String nome) {
        return vitimaService.buscarPorNome(nome);
    }

    // GET /vitimas/cpf/12345678901
    @GetMapping("/cpf/{cpf}")
    public Vitima buscarPorCpf(@PathVariable String cpf) {
        return vitimaService.buscarPorCpf(cpf);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vitima salvar(@Valid @RequestBody Vitima vitima) {
        return vitimaService.salvar(vitima);
    }

    @PutMapping("/{id}")
    public Vitima atualizar(@PathVariable Long id, @Valid @RequestBody Vitima vitima) {
        return vitimaService.atualizar(id, vitima);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        vitimaService.excluir(id);
    }
}
