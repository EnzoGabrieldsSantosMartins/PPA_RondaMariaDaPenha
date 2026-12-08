package com.example.PPA_MDP.repository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.time.LocalDateTime;
import com.example.PPA_MDP.dto.PontoMapaDTO;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Ronda;
import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.model.enums.TipoRonda;

public interface RondaRepository extends JpaRepository<Ronda, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Ronda r where r.id = :id")
    Optional<Ronda> buscarParaAtualizar(Long id);

    boolean existsByIdAndAgenteId(Long id, Long agenteId);
    List<Ronda> findByVitimaId(Long vitimaId);
    List<Ronda> findByAgenteId(Long agenteId);
    List<Ronda> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);
    @Query("select r from Ronda r where r.agente.id = :agenteId and r.dataHora >= :inicio and r.dataHora < :limite")
    List<Ronda> buscarPorAgenteNoPeriodo(Long agenteId, LocalDateTime inicio, LocalDateTime limite);
    List<Ronda> findByTipoAndSituacao(TipoRonda tipo, SituacaoRonda situacao);

    @Query("""
            select new com.example.PPA_MDP.dto.PontoMapaDTO('RONDA', r.id, r.id,
                    r.dataHora, r.latitude, r.longitude)
            from Ronda r
            where r.latitude is not null and r.longitude is not null
              and (:agenteId is null or r.agente.id = :agenteId)
            """)
    List<PontoMapaDTO> pontosDoMapa(Long agenteId);
}
