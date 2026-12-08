package com.example.PPA_MDP.config;

import com.example.PPA_MDP.model.Usuario;
import com.example.PPA_MDP.model.enums.PerfilUsuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.example.PPA_MDP.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

@Configuration
public class SegurancaConfig {
    private final UsuarioRepository usuarios;

    public SegurancaConfig(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Bean
    PasswordEncoder senhas() {
        return new BCryptPasswordEncoder();
    }

    private static final class ContaAutenticada extends User {
        private final Long id;

        ContaAutenticada(Usuario usuario) {
            super(usuario.getLogin(), usuario.getSenhaHash(), usuario.isAtivo(), true, true, true,
                    Set.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())));
            this.id = usuario.getId();
        }
    }

    @Bean
    UserDetailsService identidades() {
        return login -> usuarios.findByLogin(login)
                .map(ContaAutenticada::new)
                .orElseThrow(() -> new UsernameNotFoundException("Conta não encontrada"));
    }

    // Consulta o perfil atual a cada acesso, inclusive em sessões abertas antes da desativação.
    private AuthorizationManager<RequestAuthorizationContext> permitir(PerfilUsuario... perfis) {
        var aceitos = Set.of(perfis);
        return (auth, contexto) -> {
            var identidade = auth.get();
            boolean permitido = identidade != null && identidade.isAuthenticated()
                    && identidade.getPrincipal() instanceof ContaAutenticada conta
                    && usuarios.existsByIdAndAtivoTrueAndPerfilIn(conta.id, aceitos);
            return new AuthorizationDecision(permitido);
        };
    }

    @Bean
    SecurityFilterChain acesso(HttpSecurity http) throws Exception {
        var todos = permitir(PerfilUsuario.values());
        var gestao = permitir(PerfilUsuario.ADMINISTRADOR, PerfilUsuario.COMANDO);
        return http.authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/vendor/**", "/marca.svg",
                                "/sessao/inicio", "/error").permitAll()
                        .requestMatchers("/sessao/eu").access(todos)
                        .requestMatchers("/campo/**").access(permitir(PerfilUsuario.AGENTE))
                        .requestMatchers("/usuarios", "/usuarios/**").access(permitir(PerfilUsuario.ADMINISTRADOR))
                        .anyRequest().access(gestao))
                .requestCache(c -> c.disable())
                .formLogin(f -> f.loginProcessingUrl("/sessao/entrar")
                        .usernameParameter("login").passwordParameter("senha")
                        .successHandler((req, res, auth) -> res.setStatus(204))
                        .failureHandler((req, res, ex) -> erro(res, 401, "Login ou senha inválidos."))
                        .permitAll())
                .logout(l -> l.logoutUrl("/sessao/sair").deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
                .exceptionHandling(h -> h
                        .authenticationEntryPoint((req, res, ex) -> erro(res, 401, "Entre para continuar."))
                        .accessDeniedHandler((req, res, ex) -> erro(res, 403, "Acesso negado ou sessão expirada.")))
                .build();
    }

    private static void erro(HttpServletResponse resposta, int codigo, String mensagem) throws IOException {
        resposta.setStatus(codigo);
        resposta.setContentType("application/json;charset=UTF-8");
        resposta.getWriter().write("{\"erro\":\"" + mensagem + "\"}");
    }
}
