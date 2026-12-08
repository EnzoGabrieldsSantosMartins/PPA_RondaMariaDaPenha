package com.example.PPA_MDP.service;

import com.example.PPA_MDP.dto.Coordenadas;
import java.util.List;
import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.*;
import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CampoService {
    private final UsuarioRepository usuarios;
    private final RondaService rondas;
    private final MedidaProtetivaService medidas;
    private final OcorrenciaService ocorrencias;

    public CampoService(UsuarioRepository usuarios, RondaService rondas,
                        MedidaProtetivaService medidas, OcorrenciaService ocorrencias) {
        this.usuarios = usuarios;
        this.rondas = rondas;
        this.medidas = medidas;
        this.ocorrencias = ocorrencias;
    }

    public Long agenteId(String login) {
        return usuarios.findByLogin(login).map(Usuario::getAgente).map(Agente::getId)
                .orElseThrow(() -> new RegraNegocioException("Solicite o vínculo com um agente ao administrador."));
    }

    private Ronda rondaAtribuida(String login, Long id) {
        var ronda = rondas.buscarPorId(id);
        if (!ronda.getAgente().getId().equals(agenteId(login))) {
            throw new RecursoNaoEncontradoException("Ronda", id);
        }
        return ronda;
    }

    public List<Ronda> agenda(String login) {
        return rondas.buscarPorAgente(agenteId(login));
    }

    public List<MedidaProtetiva> medidasDaRonda(String login, Long id) {
        return medidas.buscarPorVitima(rondaAtribuida(login, id).getVitima().getId());
    }

    public List<Ocorrencia> ocorrenciasDaRonda(String login, Long id) {
        rondaAtribuida(login, id);
        return ocorrencias.buscarPorRonda(id);
    }

    @Transactional
    public Ronda mudarSituacao(String login, Long id, SituacaoRonda situacao) {
        verificarAtribuicao(login, id);
        return rondas.atualizarSituacao(id, situacao);
    }

    @Transactional
    public Ronda localizar(String login, Long id, Coordenadas ponto) {
        verificarAtribuicao(login, id);
        return rondas.atualizarLocalizacao(id, ponto);
    }

    private void verificarAtribuicao(String login, Long id) {
        if (!rondas.atribuidaAoAgente(id, agenteId(login))) {
            throw new RecursoNaoEncontradoException("Ronda", id);
        }
    }

    @Transactional
    public Ocorrencia registrar(String login, Long id, Ocorrencia registro, Long medidaId) {
        registro.setRonda(rondaAtribuida(login, id));
        return ocorrencias.registrar(registro, medidaId);
    }
}
