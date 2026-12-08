package com.example.PPA_MDP.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_VITIMA")
@Data
public class Vitima {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Campo obrigatório")
    @Size(max = 100, message = "Máximo de 100 caracteres")
    @Column(length = 100, nullable = false)
    private String nome;
    @Column(length = 11, unique = true, nullable = false)
    private String cpf;
    @Size(max = 200, message = "Máximo de 200 caracteres")
    @Column(length = 200)
    private String endereco;
    @Size(max = 15, message = "Máximo de 15 caracteres")
    @Column(length = 15)
    private String telefone;
    @Size(max = 100, message = "Máximo de 100 caracteres")
    @Column(name = "contato_emergencia", length = 100)
    private String contatoEmergencia;

    // Georreferenciamento (localização da residência)
    @DecimalMin("-90")
    @DecimalMax("90")
    private Double latitude;
    @DecimalMin("-180")
    @DecimalMax("180")
    private Double longitude;

    @OneToMany(mappedBy = "vitima", fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<MedidaProtetiva> medidasProtetivas;

    @OneToMany(mappedBy = "vitima", fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Ronda> rondas;
}
