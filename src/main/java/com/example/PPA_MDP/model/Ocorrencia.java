package com.example.PPA_MDP.model;

import java.time.LocalDateTime;

import com.example.PPA_MDP.model.enums.TipoOcorrencia;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_OCORRENCIA")
@Data
public class Ocorrencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "TEXT", nullable = false)
    private String descricao;
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private TipoOcorrencia tipo;

    // Georreferenciamento (local da ocorrência)
    @DecimalMin("-90")
    @DecimalMax("90")
    private Double latitude;
    @DecimalMin("-180")
    @DecimalMax("180")
    private Double longitude;

    @ManyToOne
    @JoinColumn(name = "ronda_id_fk", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Ronda ronda;
}
