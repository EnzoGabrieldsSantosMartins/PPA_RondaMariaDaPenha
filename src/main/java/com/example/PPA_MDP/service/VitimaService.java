package com.example.PPA_MDP.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Vitima;
import com.example.PPA_MDP.repository.VitimaRepository;
import com.example.PPA_MDP.util.CpfUtil;

@Service
public class VitimaService {

    @Autowired
    private VitimaRepository vitimaRepository;

    public List<Vitima> buscarTodos() {
        return vitimaRepository.findAll();
    }

    public Vitima buscarPorId(Long id) {
        return vitimaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vítima", id));
    }

    public List<Vitima> buscarPorNome(String nome) {
        return vitimaRepository.findByNomeContainingIgnoreCase(nome);
    }

    public Vitima buscarPorCpf(String cpf) {
        String cpfLimpo = CpfUtil.normalizar(cpf);
        return vitimaRepository.findByCpf(cpfLimpo)
                .orElseThrow(() -> new RegraNegocioException("Nenhuma vítima com esse CPF"));
    }

    public Vitima salvar(Vitima vitima) {
        if (vitima.getNome() == null || vitima.getNome().isBlank()) {
            throw new RegraNegocioException("Nome da vítima é obrigatório");
        }
        vitima.setId(null);
        vitima.setCpf(CpfUtil.normalizar(vitima.getCpf()));
        if (vitimaRepository.findByCpf(vitima.getCpf()).isPresent()) {
            throw new RegraNegocioException("Já existe uma vítima com esse CPF");
        }
        return vitimaRepository.save(vitima);
    }

    public Vitima atualizar(Long id, Vitima dados) {
        Vitima existente = buscarPorId(id);
        String cpf = CpfUtil.normalizar(dados.getCpf());
        vitimaRepository.findByCpf(cpf).ifPresent(outra -> {
            if (!outra.getId().equals(id)) {
                throw new RegraNegocioException("Já existe uma vítima com esse CPF");
            }
        });
        existente.setNome(dados.getNome());
        existente.setCpf(cpf);
        existente.setEndereco(dados.getEndereco());
        existente.setTelefone(dados.getTelefone());
        existente.setContatoEmergencia(dados.getContatoEmergencia());
        existente.setLatitude(dados.getLatitude());
        existente.setLongitude(dados.getLongitude());
        return vitimaRepository.save(existente);
    }

    public void excluir(Long id) {
        buscarPorId(id);
        vitimaRepository.deleteById(id);
    }
}
