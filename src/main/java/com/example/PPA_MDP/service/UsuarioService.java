package com.example.PPA_MDP.service;

import java.util.List;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import com.example.PPA_MDP.model.enums.PerfilUsuario;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.PPA_MDP.dto.UsuarioRequest;
import com.example.PPA_MDP.exception.RecursoNaoEncontradoException;
import com.example.PPA_MDP.exception.RegraNegocioException;
import com.example.PPA_MDP.model.Usuario;
import com.example.PPA_MDP.repository.UsuarioRepository;

@Service
public class UsuarioService {

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private AgenteService agenteService;

    public List<Usuario> buscarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }

    // Dados sensíveis: a senha nunca é guardada em texto puro, só o hash (BCrypt)
    public Usuario cadastrar(UsuarioRequest req) {
        if (req.login() == null || req.login().isBlank()) {
            throw new RegraNegocioException("Login é obrigatório");
        }
        if (req.senha() == null || req.senha().length() < 6) {
            throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres");
        }
        if (req.perfil() == null) {
            throw new RegraNegocioException("Perfil do usuário é obrigatório");
        }
        if (req.login().trim().length() > 50 || req.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("Login ou senha excede o tamanho permitido.");
        }
        if (req.perfil() == PerfilUsuario.AGENTE && req.agenteId() == null) {
            throw new RegraNegocioException("Selecione o agente vinculado à conta.");
        }
        if (usuarioRepository.findByLogin(req.login().trim()).isPresent()) {
            throw new RegraNegocioException("Já existe um usuário com esse login");
        }
        Usuario u = new Usuario();
        u.setLogin(req.login().trim());
        u.setSenhaHash(encoder.encode(req.senha()));
        u.setPerfil(req.perfil());
        u.setAtivo(true);
        if (req.agenteId() != null) {
            u.setAgente(agenteService.buscarPorId(req.agenteId()));
        }
        return usuarioRepository.save(u);
    }

    public Usuario alterarAtivo(Long id, boolean ativo) {
        Usuario u = buscarPorId(id);
        u.setAtivo(ativo);
        return usuarioRepository.save(u);
    }

    // Retorna o usuário se login/senha estiverem corretos e ele estiver ativo
    public Optional<Usuario> autenticar(String login, String senha) {
        return usuarioRepository.findByLogin(login)
                .filter(Usuario::isAtivo)
                .filter(u -> encoder.matches(senha, u.getSenhaHash()));
    }

    public void excluir(Long id) {
        buscarPorId(id);
        usuarioRepository.deleteById(id);
    }
}
