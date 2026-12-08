package com.example.PPA_MDP.service;

import com.example.PPA_MDP.dto.PontoMapaDTO;
import com.example.PPA_MDP.repository.OcorrenciaRepository;
import com.example.PPA_MDP.repository.RondaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MapaService {
    private final RondaRepository rondas;
    private final OcorrenciaRepository ocorrencias;

    public MapaService(RondaRepository rondas, OcorrenciaRepository ocorrencias) {
        this.rondas = rondas;
        this.ocorrencias = ocorrencias;
    }

    public List<PontoMapaDTO> listar(Long agenteId) {
        var pontos = new ArrayList<>(rondas.pontosDoMapa(agenteId));
        pontos.addAll(ocorrencias.pontosDoMapa(agenteId));
        pontos.sort(Comparator.comparing(PontoMapaDTO::dataHora).reversed());
        return pontos;
    }
}
