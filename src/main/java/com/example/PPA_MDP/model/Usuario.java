package com.example.PPA_MDP.model;

import com.example.PPA_MDP.model.enums.PerfilUsuario;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "TB_USUARIO")
@Data
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Size(max = 50, message = "Máximo de 50 caracteres")
    @Column(length = 50, unique = true, nullable = false)
    private String login;
    // Nunca guardar a senha em texto puro: guardar apenas o hash
    @Column(name = "senha_hash", nullable = false)
    @JsonIgnore
    @ToString.Exclude
    private String senhaHash;
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PerfilUsuario perfil;
    private boolean ativo = true;

    // Usuário que também é agente de campo (opcional)
    @OneToOne
    @JoinColumn(name = "agente_id_fk")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Agente agente;
}
