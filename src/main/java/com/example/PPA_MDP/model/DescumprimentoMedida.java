package com.example.PPA_MDP.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_DESCUMPRIMENTO_MEDIDA")
@Data
public class DescumprimentoMedida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
    @Column(columnDefinition = "TEXT")
    private String descricao;

    @ManyToOne
    @JoinColumn(name = "medida_protetiva_id_fk", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private MedidaProtetiva medidaProtetiva;

    // Ocorrência em que o descumprimento foi registrado (opcional)
    @ManyToOne
    @JoinColumn(name = "ocorrencia_id_fk")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Ocorrencia ocorrencia;
}
