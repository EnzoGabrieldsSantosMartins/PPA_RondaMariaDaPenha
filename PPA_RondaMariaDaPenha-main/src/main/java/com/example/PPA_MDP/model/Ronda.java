package com.example.PPA_MDP.model;

import java.time.LocalDateTime;
import java.util.List;

import com.example.PPA_MDP.model.enums.SituacaoRonda;
import com.example.PPA_MDP.model.enums.TipoRonda;

import jakarta.persistence.*;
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
    private Double latitude;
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

    @OneToMany(mappedBy = "ronda", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Ocorrencia> ocorrencias;
}
