package com.example.PPA_MDP.controller;

import java.security.Principal;
import com.example.PPA_MDP.exception.RegraNegocioException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.dto.UsuarioRequest;
import com.example.PPA_MDP.model.Usuario;
import com.example.PPA_MDP.service.UsuarioService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.buscarTodos();
    }

    @GetMapping("/{id}")
    public Usuario buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario cadastrar(@Valid @RequestBody UsuarioRequest req) {
        return usuarioService.cadastrar(req);
    }

    // PATCH /usuarios/1/ativo?valor=false
    @PatchMapping("/{id}/ativo")
    public Usuario alterarAtivo(@PathVariable Long id, @RequestParam("valor") boolean valor, Principal usuario) {
        if (!valor) protegerPropriaConta(id, usuario);
        return usuarioService.alterarAtivo(id, valor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, Principal usuario) {
        protegerPropriaConta(id, usuario);
        usuarioService.excluir(id);
    }

    private void protegerPropriaConta(Long id, Principal usuario) {
        if (usuarioService.buscarPorId(id).getLogin().equals(usuario.getName())) {
            throw new RegraNegocioException("A conta em uso deve permanecer ativa.");
        }
    }
}
