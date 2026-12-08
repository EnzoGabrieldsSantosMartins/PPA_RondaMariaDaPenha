package com.example.PPA_MDP.controller;

import java.security.Principal;
import java.util.Map;
import com.example.PPA_MDP.repository.UsuarioRepository;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sessao")
public class SessaoController {
    private final Environment ambiente;
    private final UsuarioRepository usuarios;

    public SessaoController(Environment ambiente, UsuarioRepository usuarios) {
        this.ambiente = ambiente;
        this.usuarios = usuarios;
    }

    @GetMapping("/inicio")
    public Map<String, Object> inicio(CsrfToken csrf) {
        return Map.of("csrf", csrf.getToken(), "cabecalho", csrf.getHeaderName(),
                "demo", ambiente.acceptsProfiles(Profiles.of("demo")));
    }

    @GetMapping("/eu")
    public Map<String, String> eu(Principal principal) {
        var usuario = usuarios.findByLogin(principal.getName()).orElseThrow();
        return Map.of("login", usuario.getLogin(), "perfil", usuario.getPerfil().name());
    }
}
