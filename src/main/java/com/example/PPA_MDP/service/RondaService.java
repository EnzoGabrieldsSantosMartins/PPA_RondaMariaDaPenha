package com.example.PPA_MDP.service;

import com.example.PPA_MDP.dto.Coordenadas;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Agente;
import com.example.PPA_MDP.model.Ronda;
import com.example.PPA_MDP.model.Vitima;
import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.model.enums.TipoRonda;
import com.example.PPA_MDP.repository.RondaRepository;

@Service
public class RondaService {

    @Autowired
    private RondaRepository rondaRepository;
    @Autowired
    private VitimaService vitimaService;
    @Autowired
    private AgenteService agenteService;

    public List<Ronda> buscarTodos() {
        return rondaRepository.findAll();
    }

    public Ronda buscarPorId(Long id) {
        return rondaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ronda", id));
    }

    public List<Ronda> buscarPorVitima(Long vitimaId) {
        return rondaRepository.findByVitimaId(vitimaId);
    }

    public List<Ronda> buscarPorAgente(Long agenteId) {
        return rondaRepository.findByAgenteId(agenteId);
    }

    public List<Ronda> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("O fim do período deve ser igual ou posterior ao início.");
        }
        return rondaRepository.findByDataHoraBetween(inicio, fim);
    }

    // Visitas preventivas ainda não realizadas (organização das visitas periódicas)
    public List<Ronda> visitasPreventivasAgendadas() {
        return rondaRepository.findByTipoAndSituacao(TipoRonda.VISITA_PREVENTIVA, SituacaoRonda.AGENDADA);
    }

    // Caso de uso: "Realizar ronda Maria da Penha" / "Registrar as rondas"
    public Ronda salvar(Ronda ronda) {
        if (ronda.getVitima() == null || ronda.getVitima().getId() == null) {
            throw new RegraNegocioException("Informe a vítima atendida na ronda");
        }
        if (ronda.getAgente() == null || ronda.getAgente().getId() == null) {
            throw new RegraNegocioException("Informe o agente responsável pela ronda");
        }
        if (ronda.getDataHora() == null) {
            throw new RegraNegocioException("Data e hora da ronda são obrigatórias");
        }
        Vitima vitima = vitimaService.buscarPorId(ronda.getVitima().getId());
        Agente agente = agenteService.buscarPorId(ronda.getAgente().getId());
        ronda.setId(null);
        ronda.setVitima(vitima);
        ronda.setAgente(agente);
        if (ronda.getSituacao() == null) {
            ronda.setSituacao(SituacaoRonda.AGENDADA);
        }
        if (ronda.getTipo() == null) {
            ronda.setTipo(TipoRonda.PATRULHA);
        }
        return rondaRepository.save(ronda);
    }

    @Transactional
    public Ronda atualizar(Long id, Ronda dados) {
        Ronda existente = buscarParaAtualizar(id);
        if (dados.getDataHora() != null) {
            existente.setDataHora(dados.getDataHora());
        }
        existente.setLocal(dados.getLocal());
        existente.setObservacoes(dados.getObservacoes());
        existente.setLatitude(dados.getLatitude());
        existente.setLongitude(dados.getLongitude());
        if (dados.getTipo() != null) {
            existente.setTipo(dados.getTipo());
        }
        if (dados.getSituacao() != null && dados.getSituacao() != existente.getSituacao()) {
            validarAlteracao(existente);
            existente.setSituacao(dados.getSituacao());
        }
        return rondaRepository.save(existente);
    }

    // Ex.: AGENDADA -> EM_ANDAMENTO -> CONCLUIDA
    @Transactional
    public Ronda atualizarSituacao(Long id, SituacaoRonda novaSituacao) {
        Ronda ronda = buscarParaAtualizar(id);
        if (ronda.getSituacao() != novaSituacao) {
            validarAlteracao(ronda);
            ronda.setSituacao(novaSituacao);
        }
        return rondaRepository.save(ronda);
    }

    @Transactional
    public Ronda atualizarLocalizacao(Long id, Coordenadas ponto) {
        Ronda ronda = buscarParaAtualizar(id);
        validarAlteracao(ronda);
        ronda.setLatitude(ponto.latitude());
        ronda.setLongitude(ponto.longitude());
        return rondaRepository.save(ronda);
    }

    public boolean atribuidaAoAgente(Long id, Long agenteId) {
        return rondaRepository.existsByIdAndAgenteId(id, agenteId);
    }

    private Ronda buscarParaAtualizar(Long id) {
        return rondaRepository.buscarParaAtualizar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ronda", id));
    }

    private void validarAlteracao(Ronda ronda) {
        if (ronda.getSituacao() == SituacaoRonda.CONCLUIDA
                || ronda.getSituacao() == SituacaoRonda.CANCELADA) {
            throw new RegraNegocioException("Ronda já finalizada não pode mudar de situação");
        }
    }

    public void excluir(Long id) {
        buscarPorId(id);
        rondaRepository.deleteById(id);
    }
}
