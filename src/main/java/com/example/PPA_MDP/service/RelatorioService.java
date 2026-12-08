package com.example.PPA_MDP.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.dto.RelatorioAgenteDTO;
import com.example.PPA_MDP.dto.RelatorioOcorrenciasDTO;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Agente;
import com.example.PPA_MDP.model.Ocorrencia;
import com.example.PPA_MDP.model.Ronda;
import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.model.enums.TipoOcorrencia;
import com.example.PPA_MDP.model.enums.TipoRonda;
import com.example.PPA_MDP.repository.OcorrenciaRepository;
import com.example.PPA_MDP.repository.RondaRepository;

@Service
public class RelatorioService {

    @Autowired
    private OcorrenciaRepository ocorrenciaRepository;
    @Autowired
    private RondaRepository rondaRepository;
    @Autowired
    private AgenteService agenteService;

    // Relatório sobre as ocorrências no período
    public RelatorioOcorrenciasDTO ocorrencias(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        List<Ocorrencia> lista = ocorrenciaRepository.buscarNoPeriodo(inicio.atStartOfDay(), limiteExclusivo(fim));

        Map<TipoOcorrencia, Long> porTipo = new EnumMap<>(TipoOcorrencia.class);
        for (TipoOcorrencia tipo : TipoOcorrencia.values()) {
            porTipo.put(tipo, 0L);
        }
        lista.forEach(o -> porTipo.merge(o.getTipo(), 1L, Long::sum));
        return new RelatorioOcorrenciasDTO(inicio, fim, lista.size(), porTipo);
    }

    // Relatório sobre a ação de um policial no período
    public RelatorioAgenteDTO agente(Long agenteId, LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        Agente agente = agenteService.buscarPorId(agenteId);
        LocalDateTime de = inicio.atStartOfDay();
        LocalDateTime ate = limiteExclusivo(fim);

        List<Ronda> rondas = rondaRepository.buscarPorAgenteNoPeriodo(agenteId, de, ate);
        long concluidas = rondas.stream().filter(r -> r.getSituacao() == SituacaoRonda.CONCLUIDA).count();
        long visitas = rondas.stream().filter(r -> r.getTipo() == TipoRonda.VISITA_PREVENTIVA).count();
        long ocorrencias = ocorrenciaRepository.contarPorAgenteNoPeriodo(agenteId, de, ate);

        return new RelatorioAgenteDTO(agente.getId(), agente.getNome(), agente.getMatricula(),
                inicio, fim, rondas.size(), concluidas, visitas, ocorrencias);
    }

    // Mesmo relatório para todos os agentes
    public List<RelatorioAgenteDTO> todosAgentes(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        return agenteService.buscarTodos().stream()
                .map(a -> agente(a.getId(), inicio, fim))
                .toList();
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new RegraNegocioException("Período inválido: informe inicio e fim (fim >= inicio)");
        }
    }

    // Menor que a meia-noite seguinte inclui o dia final com qualquer precisão do banco.
    private LocalDateTime limiteExclusivo(LocalDate fim) {
        return fim.plusDays(1).atStartOfDay();
    }
}
