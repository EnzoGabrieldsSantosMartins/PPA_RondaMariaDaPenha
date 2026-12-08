package com.example.PPA_MDP.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.PPA_MDP.dto.SituacaoAgressorDTO;
import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Agressor;
import com.example.PPA_MDP.model.MedidaProtetiva;
import com.example.PPA_MDP.model.Vitima;
import com.example.PPA_MDP.model.enums.StatusMedida;
import com.example.PPA_MDP.repository.DescumprimentoMedidaRepository;
import com.example.PPA_MDP.repository.MedidaProtetivaRepository;

@Service
public class MedidaProtetivaService {

    @Autowired
    private MedidaProtetivaRepository medidaRepository;
    @Autowired
    private DescumprimentoMedidaRepository descumprimentoRepository;
    @Autowired
    private VitimaService vitimaService;
    @Autowired
    private AgressorService agressorService;

    public List<MedidaProtetiva> buscarTodos() {
        return medidaRepository.findAll();
    }

    public MedidaProtetiva buscarPorId(Long id) {
        return medidaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Medida protetiva", id));
    }

    public List<MedidaProtetiva> buscarPorVitima(Long vitimaId) {
        return medidaRepository.findByVitimaId(vitimaId);
    }

    public List<MedidaProtetiva> buscarPorAgressor(Long agressorId) {
        return medidaRepository.findByAgressorId(agressorId);
    }

    // Associação direta entre a medida, a vítima e o agressor
    public MedidaProtetiva salvar(MedidaProtetiva medida) {
        if (medida.getVitima() == null || medida.getVitima().getId() == null) {
            throw new RegraNegocioException("Informe a vítima da medida protetiva");
        }
        if (medida.getAgressor() == null || medida.getAgressor().getId() == null) {
            throw new RegraNegocioException("Informe o agressor da medida protetiva");
        }
        if (medida.getTipo() == null || medida.getTipo().isBlank()) {
            throw new RegraNegocioException("Tipo da medida protetiva é obrigatório");
        }
        if (medida.getDataInicio() == null) {
            throw new RegraNegocioException("Data de início é obrigatória");
        }
        validarDatas(medida);

        Vitima vitima = vitimaService.buscarPorId(medida.getVitima().getId());
        Agressor agressor = agressorService.buscarPorId(medida.getAgressor().getId());
        medida.setId(null);
        medida.setVitima(vitima);
        medida.setAgressor(agressor);
        if (medida.getStatus() == null) {
            medida.setStatus(StatusMedida.ATIVA);
        }
        return medidaRepository.save(medida);
    }

    public MedidaProtetiva atualizar(Long id, MedidaProtetiva dados) {
        MedidaProtetiva existente = buscarPorId(id);
        if (dados.getDataInicio() == null) {
            throw new RegraNegocioException("Data de início é obrigatória");
        }
        validarDatas(dados);
        existente.setTipo(dados.getTipo());
        existente.setDataInicio(dados.getDataInicio());
        existente.setDataFim(dados.getDataFim());
        if (dados.getStatus() != null) {
            existente.setStatus(dados.getStatus());
        }
        return medidaRepository.save(existente);
    }

    // Caso de uso: "Atualizar status de medidas protetivas"
    public MedidaProtetiva atualizarStatus(Long id, StatusMedida novoStatus) {
        MedidaProtetiva medida = buscarPorId(id);
        medida.setStatus(novoStatus);
        return medidaRepository.save(medida);
    }

    // Caso de uso: "Consultar e validar medidas protetivas"
    public boolean estaVigente(Long id) {
        MedidaProtetiva m = buscarPorId(id);
        return vigenteHoje(m);
    }

    private boolean vigenteHoje(MedidaProtetiva m) {
        LocalDate hoje = LocalDate.now();
        boolean dentroDoPrazo = (m.getDataInicio() == null || !hoje.isBefore(m.getDataInicio()))
                && (m.getDataFim() == null || !hoje.isAfter(m.getDataFim()));
        return m.getStatus() == StatusMedida.ATIVA && dentroDoPrazo;
    }

    // Marca como VENCIDA toda medida ATIVA cuja data fim já passou
    @Transactional
    public int atualizarMedidasVencidas() {
        List<MedidaProtetiva> vencidas =
                medidaRepository.findByStatusAndDataFimBefore(StatusMedida.ATIVA, LocalDate.now());
        vencidas.forEach(m -> m.setStatus(StatusMedida.VENCIDA));
        medidaRepository.saveAll(vencidas);
        return vencidas.size();
    }

    // "Puxar a situação de medida protetiva do agressor" (usado pelos agentes em campo)
    public SituacaoAgressorDTO consultarSituacaoAgressor(Long agressorId) {
        Agressor agressor = agressorService.buscarPorId(agressorId);
        List<MedidaProtetiva> medidas = medidaRepository.findByAgressorId(agressorId);
        long ativas = medidas.stream().filter(this::vigenteHoje).count();
        long descumprimentos = descumprimentoRepository.countByMedidaProtetivaAgressorId(agressorId);
        return new SituacaoAgressorDTO(agressor.getId(), agressor.getNome(), ativas > 0,
                ativas, descumprimentos, medidas);
    }

    public void excluir(Long id) {
        buscarPorId(id);
        medidaRepository.deleteById(id);
    }

    private void validarDatas(MedidaProtetiva m) {
        if (m.getDataInicio() != null && m.getDataFim() != null
                && m.getDataFim().isBefore(m.getDataInicio())) {
            throw new RegraNegocioException("Data fim não pode ser anterior à data de início");
        }
    }
}
