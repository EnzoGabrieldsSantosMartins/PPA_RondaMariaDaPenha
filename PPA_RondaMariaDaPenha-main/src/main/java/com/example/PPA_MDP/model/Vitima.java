package com.example.PPA_MDP.model;

import java.util.List;

import jakarta.persistence.*;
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
    @Column(length = 100, nullable = false)
    private String nome;
    @Column(length = 11, unique = true, nullable = false)
    private String cpf;
    @Column(length = 200)
    private String endereco;
    @Column(length = 15)
    private String telefone;
    @Column(name = "contato_emergencia", length = 100)
    private String contatoEmergencia;

    // Georreferenciamento (localização da residência)
    private Double latitude;
    private Double longitude;

    @OneToMany(mappedBy = "vitima", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<MedidaProtetiva> medidasProtetivas;

    @OneToMany(mappedBy = "vitima", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Ronda> rondas;
}
