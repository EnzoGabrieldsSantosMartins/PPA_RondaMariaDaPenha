package com.example.PPA_MDP.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.MedidaProtetiva;
import com.example.PPA_MDP.model.enums.StatusMedida;

public interface MedidaProtetivaRepository extends JpaRepository<MedidaProtetiva, Long> {
    List<MedidaProtetiva> findByVitimaId(Long vitimaId);
    List<MedidaProtetiva> findByAgressorId(Long agressorId);
    List<MedidaProtetiva> findByAgressorIdAndStatus(Long agressorId, StatusMedida status);
    List<MedidaProtetiva> findByStatusAndDataFimBefore(StatusMedida status, LocalDate data);
}
