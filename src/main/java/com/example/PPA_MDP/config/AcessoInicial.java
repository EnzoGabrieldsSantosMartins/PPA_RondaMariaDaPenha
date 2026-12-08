package com.example.PPA_MDP.config;

import com.example.PPA_MDP.dto.UsuarioRequest;
import com.example.PPA_MDP.model.enums.PerfilUsuario;
import com.example.PPA_MDP.repository.UsuarioRepository;
import com.example.PPA_MDP.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@Profile({"mysql", "xampp"})
public class AcessoInicial implements CommandLineRunner {
    private final UsuarioRepository contas;
    private final UsuarioService usuarios;
    private final Environment ambiente;

    public AcessoInicial(UsuarioRepository contas, UsuarioService usuarios, Environment ambiente) {
        this.contas = contas;
        this.usuarios = usuarios;
        this.ambiente = ambiente;
    }

    @Override
    public void run(String... args) {
        if (contas.existsByPerfilAndAtivoTrue(PerfilUsuario.ADMINISTRADOR)) return;
        String usuario = ambiente.getProperty("RONDA_ADMIN_LOGIN", "admin");
        String senha = ambiente.getProperty("RONDA_ADMIN_SENHA");
        if (senha == null || senha.length() < 10) {
            throw new IllegalStateException("Defina RONDA_ADMIN_SENHA com ao menos 10 caracteres para criar o primeiro administrador.");
        }
        usuarios.cadastrar(new UsuarioRequest(usuario, senha, PerfilUsuario.ADMINISTRADOR, null));
    }
}
