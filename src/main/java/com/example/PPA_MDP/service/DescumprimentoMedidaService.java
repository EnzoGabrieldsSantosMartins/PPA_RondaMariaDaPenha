package com.example.PPA_MDP.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.dto.DescumprimentoRequest;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.DescumprimentoMedida;
import com.example.PPA_MDP.model.MedidaProtetiva;
import com.example.PPA_MDP.model.Ocorrencia;
import com.example.PPA_MDP.repository.DescumprimentoMedidaRepository;
import com.example.PPA_MDP.repository.OcorrenciaRepository;

@Service
public class DescumprimentoMedidaService {

    @Autowired
    private DescumprimentoMedidaRepository descumprimentoRepository;
    @Autowired
    private OcorrenciaRepository ocorrenciaRepository;
    @Autowired
    private MedidaProtetivaService medidaService;

    public List<DescumprimentoMedida> buscarPorMedida(Long medidaId) {
        return descumprimentoRepository.findByMedidaProtetivaId(medidaId);
    }

    public DescumprimentoMedida registrar(DescumprimentoRequest req) {
        if (req.medidaProtetivaId() == null) {
            throw new RegraNegocioException("Informe a medida protetiva descumprida");
        }
        MedidaProtetiva medida = medidaService.buscarPorId(req.medidaProtetivaId());

        DescumprimentoMedida d = new DescumprimentoMedida();
        d.setMedidaProtetiva(medida);
        d.setDescricao(req.descricao());
        d.setDataHora(req.dataHora() != null ? req.dataHora() : LocalDateTime.now());

        if (req.ocorrenciaId() != null) {
            Ocorrencia o = ocorrenciaRepository.findById(req.ocorrenciaId())
                    .orElseThrow(() -> new RegraNegocioException("Ocorrência informada não existe"));
            if (!medida.getVitima().getId().equals(o.getRonda().getVitima().getId())) {
                throw new RegraNegocioException("A medida informada pertence a outra assistida.");
            }
            d.setOcorrencia(o);
        }
        return descumprimentoRepository.save(d);
    }
}
