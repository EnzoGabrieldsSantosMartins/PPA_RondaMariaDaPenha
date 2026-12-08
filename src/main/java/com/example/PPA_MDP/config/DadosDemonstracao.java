package com.example.PPA_MDP.config;

import java.time.LocalDate;
import java.time.LocalTime;
import com.example.PPA_MDP.dto.UsuarioRequest;
import com.example.PPA_MDP.model.*;
import com.example.PPA_MDP.model.enums.*;
import com.example.PPA_MDP.repository.*;
import com.example.PPA_MDP.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DadosDemonstracao implements CommandLineRunner {
    private final AgenteRepository agentes;
    private final VitimaRepository vitimas;
    private final AgressorRepository agressores;
    private final MedidaProtetivaRepository medidas;
    private final RondaRepository rondas;
    private final OcorrenciaRepository ocorrencias;
    private final UsuarioService usuarios;

    public DadosDemonstracao(AgenteRepository agentes, VitimaRepository vitimas, AgressorRepository agressores,
            MedidaProtetivaRepository medidas, RondaRepository rondas, OcorrenciaRepository ocorrencias,
            UsuarioService usuarios) {
        this.agentes = agentes;
        this.vitimas = vitimas;
        this.agressores = agressores;
        this.medidas = medidas;
        this.rondas = rondas;
        this.ocorrencias = ocorrencias;
        this.usuarios = usuarios;
    }

    @Override
    @Transactional
    public void run(String... args) {
        var clara = agente("Clara Matos", "DEMO-01");
        var luiz = agente("Luiz Prado", "DEMO-02");
        var ana = assistida("Ana Flor", "00000000001", "Unidade Ipê");
        var lia = assistida("Lia Monte", "00000000002", "Unidade Cedro");
        var bia = assistida("Beatriz Luz", "00000000003", "Unidade Oliva");
        var agressor = new Agressor();
        agressor.setNome("Pessoa fictícia A");
        agressor.setCpf("00000000004");
        agressores.save(agressor);
        var medida = new MedidaProtetiva();
        medida.setVitima(ana);
        medida.setAgressor(agressor);
        medida.setTipo("Proibição de aproximação");
        medida.setStatus(StatusMedida.ATIVA);
        medida.setDataInicio(LocalDate.now().minusDays(5));
        medida.setDataFim(LocalDate.now().plusDays(45));
        medidas.save(medida);

        var primeira = agenda(ana, clara, 0, 9, 0, TipoRonda.VISITA_PREVENTIVA, SituacaoRonda.AGENDADA);
        var segunda = agenda(lia, luiz, 0, 11, 30, TipoRonda.PATRULHA, SituacaoRonda.EM_ANDAMENTO);
        var terceira = agenda(bia, clara, 0, 14, 0, TipoRonda.VISITA_PREVENTIVA, SituacaoRonda.AGENDADA);
        agenda(lia, luiz, 1, 10, 0, TipoRonda.VISITA_PREVENTIVA, SituacaoRonda.AGENDADA);
        var anterior = agenda(ana, clara, -1, 16, 0, TipoRonda.PATRULHA, SituacaoRonda.CONCLUIDA);
        // Pontos ilustrativos na Região Metropolitana de Salvador, usados apenas no perfil demo.
        primeira.setLatitude(-12.975);
        primeira.setLongitude(-38.514);
        segunda.setLatitude(-12.896);
        segunda.setLongitude(-38.327);
        terceira.setLatitude(-12.699);
        terceira.setLongitude(-38.326);
        var registro = new Ocorrencia();
        registro.setLatitude(-12.936);
        registro.setLongitude(-38.488);
        registro.setRonda(anterior);
        registro.setTipo(TipoOcorrencia.OUTRO);
        registro.setDescricao("Atendimento simulado para apresentação da turma.");
        registro.setDataHora(anterior.getDataHora().plusMinutes(15));
        ocorrencias.save(registro);

        usuarios.cadastrar(new UsuarioRequest("admin", "RondaDemo123", PerfilUsuario.ADMINISTRADOR, null));
        usuarios.cadastrar(new UsuarioRequest("campo", "RondaDemo123", PerfilUsuario.AGENTE, clara.getId()));
        usuarios.cadastrar(new UsuarioRequest("comando", "RondaDemo123", PerfilUsuario.COMANDO, null));
    }

    private Agente agente(String nome, String matricula) {
        var agente = new Agente();
        agente.setNome(nome);
        agente.setMatricula(matricula);
        return agentes.save(agente);
    }

    private Vitima assistida(String nome, String cpf, String local) {
        var vitima = new Vitima();
        vitima.setNome(nome);
        vitima.setCpf(cpf);
        vitima.setEndereco(local);
        return vitimas.save(vitima);
    }

    private Ronda agenda(Vitima vitima, Agente agente, int dias, int hora, int minuto,
                         TipoRonda tipo, SituacaoRonda situacao) {
        var ronda = new Ronda();
        ronda.setVitima(vitima);
        ronda.setAgente(agente);
        ronda.setLocal(vitima.getEndereco());
        ronda.setDataHora(LocalDate.now().plusDays(dias).atTime(LocalTime.of(hora, minuto)));
        ronda.setTipo(tipo);
        ronda.setSituacao(situacao);
        return rondas.save(ronda);
    }
}
