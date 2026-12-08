package com.example.PPA_MDP.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Agente;
import com.example.PPA_MDP.repository.AgenteRepository;

@Service
public class AgenteService {

    @Autowired
    private AgenteRepository agenteRepository;

    public List<Agente> buscarTodos() {
        return agenteRepository.findAll();
    }

    public Agente buscarPorId(Long id) {
        return agenteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agente", id));
    }

    public Agente buscarPorMatricula(String matricula) {
        return agenteRepository.findByMatricula(matricula)
                .orElseThrow(() -> new RegraNegocioException("Nenhum agente com essa matrícula"));
    }

    public Agente salvar(Agente agente) {
        if (agente.getNome() == null || agente.getNome().isBlank()) {
            throw new RegraNegocioException("Nome do agente é obrigatório");
        }
        if (agente.getMatricula() == null || agente.getMatricula().isBlank()) {
            throw new RegraNegocioException("Matrícula é obrigatória");
        }
        agente.setId(null);
        if (agenteRepository.findByMatricula(agente.getMatricula()).isPresent()) {
            throw new RegraNegocioException("Já existe um agente com essa matrícula");
        }
        return agenteRepository.save(agente);
    }

    public Agente atualizar(Long id, Agente dados) {
        Agente existente = buscarPorId(id);
        agenteRepository.findByMatricula(dados.getMatricula()).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new RegraNegocioException("Já existe um agente com essa matrícula");
            }
        });
        existente.setNome(dados.getNome());
        existente.setMatricula(dados.getMatricula());
        existente.setPosto(dados.getPosto());
        existente.setContato(dados.getContato());
        return agenteRepository.save(existente);
    }

    public void excluir(Long id) {
        buscarPorId(id);
        agenteRepository.deleteById(id);
    }
}
