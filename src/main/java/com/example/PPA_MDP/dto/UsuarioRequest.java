package com.example.PPA_MDP.dto;

import com.example.PPA_MDP.model.enums.PerfilUsuario;

public record UsuarioRequest(
        String login,
        String senha,
        PerfilUsuario perfil,
        Long agenteId) {
}
