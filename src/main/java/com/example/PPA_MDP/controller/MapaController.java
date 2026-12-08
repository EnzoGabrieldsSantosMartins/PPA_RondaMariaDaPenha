package com.example.PPA_MDP.controller;

import java.security.Principal;
import java.util.List;
import com.example.PPA_MDP.dto.PontoMapaDTO;
import com.example.PPA_MDP.service.CampoService;
import com.example.PPA_MDP.service.MapaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MapaController {
    private final MapaService mapa;
    private final CampoService campo;

    public MapaController(MapaService mapa, CampoService campo) {
        this.mapa = mapa;
        this.campo = campo;
    }

    @GetMapping("/mapa/pontos")
    public List<PontoMapaDTO> gestao() {
        return mapa.listar(null);
    }

    @GetMapping("/campo/mapa/pontos")
    public List<PontoMapaDTO> doAgente(Principal usuario) {
        return mapa.listar(campo.agenteId(usuario.getName()));
    }
}
