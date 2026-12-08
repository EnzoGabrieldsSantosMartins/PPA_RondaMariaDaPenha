package com.example.PPA_MDP.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.dto.SituacaoAgressorDTO;
import com.example.PPA_MDP.model.Agressor;
import com.example.PPA_MDP.service.AgressorService;
import com.example.PPA_MDP.service.MedidaProtetivaService;

@RestController
@RequestMapping("/agressores")
public class AgressorController {

    @Autowired
    private AgressorService agressorService;
    @Autowired
    private MedidaProtetivaService medidaService;

    @GetMapping
    public List<Agressor> listar() {
        return agressorService.buscarTodos();
    }

    @GetMapping("/{id}")
    public Agressor buscarPorId(@PathVariable Long id) {
        return agressorService.buscarPorId(id);
    }

    // GET /agressores/busca?nome=joao
    @GetMapping("/busca")
    public List<Agressor> buscarPorNome(@RequestParam String nome) {
        return agressorService.buscarPorNome(nome);
    }

    @GetMapping("/cpf/{cpf}")
    public Agressor buscarPorCpf(@PathVariable String cpf) {
        return agressorService.buscarPorCpf(cpf);
    }

    // Situação das medidas protetivas do agressor (consulta do agente em campo)
    @GetMapping("/{id}/situacao")
    public SituacaoAgressorDTO situacao(@PathVariable Long id) {
        return medidaService.consultarSituacaoAgressor(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agressor salvar(@Valid @RequestBody Agressor agressor) {
        return agressorService.salvar(agressor);
    }

    @PutMapping("/{id}")
    public Agressor atualizar(@PathVariable Long id, @Valid @RequestBody Agressor agressor) {
        return agressorService.atualizar(id, agressor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        agressorService.excluir(id);
    }
}
