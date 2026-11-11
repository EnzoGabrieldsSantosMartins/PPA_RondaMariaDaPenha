package com.example.PPA_MDP.model;

import java.util.List;

import jakarta.persistence.*;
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
    @Column(length = 100, nullable = false)
    private String nome;
    @Column(length = 20, unique = true, nullable = false)
    private String matricula;
    @Column(length = 50)
    private String posto;
    @Column(length = 15)
    private String contato;

    @OneToMany(mappedBy = "agente", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Ronda> rondas;
}
