package com.example.PPA_MDP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.DescumprimentoMedida;

public interface DescumprimentoMedidaRepository extends JpaRepository<DescumprimentoMedida, Long> {
    List<DescumprimentoMedida> findByMedidaProtetivaId(Long medidaId);
    long countByMedidaProtetivaAgressorId(Long agressorId);
}
