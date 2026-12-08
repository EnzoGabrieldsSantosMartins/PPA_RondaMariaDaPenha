package com.example.PPA_MDP.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_AGENTE")
@Data
public class Agente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Campo obrigatório")
    @Size(max = 100, message = "Máximo de 100 caracteres")
    @Column(length = 100, nullable = false)
    private String nome;
    @NotBlank(message = "Campo obrigatório")
    @Size(max = 20, message = "Máximo de 20 caracteres")
    @Column(length = 20, unique = true, nullable = false)
    private String matricula;
    @Size(max = 50, message = "Máximo de 50 caracteres")
    @Column(length = 50)
    private String posto;
    @Size(max = 15, message = "Máximo de 15 caracteres")
    @Column(length = 15)
    private String contato;

    @OneToMany(mappedBy = "agente", fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Ronda> rondas;
}
