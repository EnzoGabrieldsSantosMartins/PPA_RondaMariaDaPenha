package com.example.PPA_MDP.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Agressor;
import com.example.PPA_MDP.repository.AgressorRepository;
import com.example.PPA_MDP.util.CpfUtil;

@Service
public class AgressorService {

    @Autowired
    private AgressorRepository agressorRepository;

    public List<Agressor> buscarTodos() {
        return agressorRepository.findAll();
    }

    public Agressor buscarPorId(Long id) {
        return agressorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agressor", id));
    }

    public List<Agressor> buscarPorNome(String nome) {
        return agressorRepository.findByNomeContainingIgnoreCase(nome);
    }

    public Agressor buscarPorCpf(String cpf) {
        String cpfLimpo = CpfUtil.normalizar(cpf);
        return agressorRepository.findByCpf(cpfLimpo)
                .orElseThrow(() -> new RegraNegocioException("Nenhum agressor com esse CPF"));
    }

    public Agressor salvar(Agressor agressor) {
        if (agressor.getNome() == null || agressor.getNome().isBlank()) {
            throw new RegraNegocioException("Nome do agressor é obrigatório");
        }
        agressor.setId(null);
        agressor.setCpf(CpfUtil.normalizar(agressor.getCpf()));
        if (agressorRepository.findByCpf(agressor.getCpf()).isPresent()) {
            throw new RegraNegocioException("Já existe um agressor com esse CPF");
        }
        return agressorRepository.save(agressor);
    }

    public Agressor atualizar(Long id, Agressor dados) {
        Agressor existente = buscarPorId(id);
        String cpf = CpfUtil.normalizar(dados.getCpf());
        agressorRepository.findByCpf(cpf).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new RegraNegocioException("Já existe um agressor com esse CPF");
            }
        });
        existente.setNome(dados.getNome());
        existente.setCpf(cpf);
        existente.setEndereco(dados.getEndereco());
        existente.setTelefone(dados.getTelefone());
        existente.setHistoricoJudicial(dados.getHistoricoJudicial());
        return agressorRepository.save(existente);
    }

    public void excluir(Long id) {
        buscarPorId(id);
        agressorRepository.deleteById(id);
    }
}
