package com.example.PPA_MDP.model;

import java.time.LocalDate;
import java.util.List;

import com.example.PPA_MDP.model.enums.StatusMedida;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_MEDIDA_PROTETIVA")
@Data
public class MedidaProtetiva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Campo obrigatório")
    @Size(max = 100, message = "Máximo de 100 caracteres")
    @Column(length = 100, nullable = false)
    private String tipo;
    @Column(name = "data_inicio")
    private LocalDate dataInicio;
    @Column(name = "data_fim")
    private LocalDate dataFim;
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private StatusMedida status;

    @ManyToOne
    @JoinColumn(name = "vitima_id_fk", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Vitima vitima;

    @ManyToOne
    @JoinColumn(name = "agressor_id_fk", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Agressor agressor;

    // Histórico de descumprimento desta medida
    @OneToMany(mappedBy = "medidaProtetiva", fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<DescumprimentoMedida> descumprimentos;
}
