package com.example.PPA_MDP.repository;

import java.util.Optional;
import java.util.Set;
import com.example.PPA_MDP.model.enums.PerfilUsuario;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByPerfilAndAtivoTrue(PerfilUsuario perfil);
    boolean existsByIdAndAtivoTrueAndPerfilIn(Long id, Set<PerfilUsuario> perfis);
    Optional<Usuario> findByLogin(String login);
}
