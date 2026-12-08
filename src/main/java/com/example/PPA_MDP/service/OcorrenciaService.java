package com.example.PPA_MDP.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.PPA_MDP.dto.DescumprimentoRequest;
import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Ocorrencia;
import com.example.PPA_MDP.model.Ronda;
import com.example.PPA_MDP.model.enums.TipoOcorrencia;
import com.example.PPA_MDP.repository.OcorrenciaRepository;

@Service
public class OcorrenciaService {

    @Autowired
    private OcorrenciaRepository ocorrenciaRepository;
    @Autowired
    private RondaService rondaService;
    @Autowired
    private DescumprimentoMedidaService descumprimentoService;

    public List<Ocorrencia> buscarTodos() {
        return ocorrenciaRepository.findAll();
    }

    public Ocorrencia buscarPorId(Long id) {
        return ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));
    }

    public List<Ocorrencia> buscarPorRonda(Long rondaId) {
        return ocorrenciaRepository.findByRondaId(rondaId);
    }

    public List<Ocorrencia> buscarPorVitima(Long vitimaId) {
        return ocorrenciaRepository.findByRondaVitimaId(vitimaId);
    }

    /**
     * Caso de uso: "Registrar ocorrências e atendimentos".
     * Se a ocorrência for DESCUMPRIMENTO_MEDIDA, é obrigatório informar a medida
     * descumprida; o histórico de descumprimento é criado automaticamente.
     */
    @Transactional
    public Ocorrencia registrar(Ocorrencia ocorrencia, Long medidaProtetivaId) {
        if (ocorrencia.getRonda() == null || ocorrencia.getRonda().getId() == null) {
            throw new RegraNegocioException("Informe a ronda em que a ocorrência foi registrada");
        }
        if (ocorrencia.getDescricao() == null || ocorrencia.getDescricao().isBlank()) {
            throw new RegraNegocioException("Descrição da ocorrência é obrigatória");
        }
        if (ocorrencia.getTipo() == null) {
            throw new RegraNegocioException("Tipo da ocorrência é obrigatório");
        }
        boolean descumprimento = ocorrencia.getTipo() == TipoOcorrencia.DESCUMPRIMENTO_MEDIDA;
        if (descumprimento && medidaProtetivaId == null) {
            throw new RegraNegocioException("Informe a medida protetiva descumprida");
        }

        Ronda ronda = rondaService.buscarPorId(ocorrencia.getRonda().getId());
        ocorrencia.setId(null);
        ocorrencia.setRonda(ronda);
        if (ocorrencia.getDataHora() == null) {
            ocorrencia.setDataHora(LocalDateTime.now());
        }
        Ocorrencia salva = ocorrenciaRepository.save(ocorrencia);

        if (descumprimento) {
            descumprimentoService.registrar(new DescumprimentoRequest(
                    medidaProtetivaId, salva.getId(), salva.getDescricao(), salva.getDataHora()));
        }
        return salva;
    }

    public void excluir(Long id) {
        buscarPorId(id);
        ocorrenciaRepository.deleteById(id);
    }
}
