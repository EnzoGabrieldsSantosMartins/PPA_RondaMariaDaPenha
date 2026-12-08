package com.example.PPA_MDP.controller;

import com.example.PPA_MDP.dto.Coordenadas;
import java.security.Principal;
import java.util.List;
import com.example.PPA_MDP.model.*;
import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.service.CampoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/campo/rondas")
public class CampoController {
    private final CampoService campo;

    public CampoController(CampoService campo) {
        this.campo = campo;
    }

    @GetMapping
    public List<Ronda> agenda(Principal usuario) {
        return campo.agenda(usuario.getName());
    }

    @GetMapping("/{id}/medidas")
    public List<MedidaProtetiva> medidas(Principal usuario, @PathVariable Long id) {
        return campo.medidasDaRonda(usuario.getName(), id);
    }

    @GetMapping("/{id}/ocorrencias")
    public List<Ocorrencia> ocorrencias(Principal usuario, @PathVariable Long id) {
        return campo.ocorrenciasDaRonda(usuario.getName(), id);
    }

    @PatchMapping("/{id}/situacao")
    public Ronda alterar(Principal usuario, @PathVariable Long id, @RequestParam("valor") SituacaoRonda situacao) {
        return campo.mudarSituacao(usuario.getName(), id, situacao);
    }

    @PatchMapping("/{id}/localizacao")
    public Ronda localizar(Principal usuario, @PathVariable Long id, @Valid @RequestBody Coordenadas ponto) {
        return campo.localizar(usuario.getName(), id, ponto);
    }

    @PostMapping("/{id}/ocorrencias")
    @ResponseStatus(HttpStatus.CREATED)
    public Ocorrencia registrar(Principal usuario, @PathVariable Long id, @Valid @RequestBody Ocorrencia registro,
                                @RequestParam(required = false) Long medidaProtetivaId) {
        return campo.registrar(usuario.getName(), id, registro, medidaProtetivaId);
    }
}
