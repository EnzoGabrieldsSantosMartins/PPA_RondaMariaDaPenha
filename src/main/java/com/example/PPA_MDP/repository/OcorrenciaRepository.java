package com.example.PPA_MDP.repository;

import java.time.LocalDateTime;
import com.example.PPA_MDP.dto.PontoMapaDTO;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.PPA_MDP.model.Ocorrencia;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    List<Ocorrencia> findByRondaId(Long rondaId);
    List<Ocorrencia> findByRondaVitimaId(Long vitimaId);
    @Query("select o from Ocorrencia o where o.dataHora >= :inicio and o.dataHora < :limite")
    List<Ocorrencia> buscarNoPeriodo(LocalDateTime inicio, LocalDateTime limite);

    @Query("select count(o) from Ocorrencia o where o.ronda.agente.id = :agenteId " +
           "and o.dataHora >= :inicio and o.dataHora < :limite")
    long contarPorAgenteNoPeriodo(Long agenteId, LocalDateTime inicio, LocalDateTime limite);

    @Query("""
            select new com.example.PPA_MDP.dto.PontoMapaDTO('OCORRENCIA', o.id, o.ronda.id,
                    o.dataHora, o.latitude, o.longitude)
            from Ocorrencia o
            where o.latitude is not null and o.longitude is not null
              and (:agenteId is null or o.ronda.agente.id = :agenteId)
            """)
    List<PontoMapaDTO> pontosDoMapa(Long agenteId);
}
