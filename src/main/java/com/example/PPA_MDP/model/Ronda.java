package com.example.PPA_MDP.model;

import java.time.LocalDateTime;
import java.util.List;

import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.model.enums.TipoRonda;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_RONDA")
@Data
public class Ronda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
    @Size(max = 200, message = "Máximo de 200 caracteres")
    @Column(length = 200)
    private String local;
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private SituacaoRonda situacao;
    // Diferencia ronda comum de visita preventiva
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private TipoRonda tipo;
    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // Georreferenciamento (onde a ronda foi realizada)
    @DecimalMin("-90")
    @DecimalMax("90")
    private Double latitude;
    @DecimalMin("-180")
    @DecimalMax("180")
    private Double longitude;

    @ManyToOne
    @JoinColumn(name = "vitima_id_fk", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Vitima vitima;

    @ManyToOne
    @JoinColumn(name = "agente_id_fk", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Agente agente;

    @OneToMany(mappedBy = "ronda", fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Ocorrencia> ocorrencias;
}
