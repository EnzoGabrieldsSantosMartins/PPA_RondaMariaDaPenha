package com.example.PPA_MDP.model;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_AGRESSOR")
@Data
public class Agressor {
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
    @Column(name = "historico_judicial", columnDefinition = "TEXT")
    private String historicoJudicial;

    @OneToMany(mappedBy = "agressor", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<MedidaProtetiva> medidasProtetivas;
}
