package com.example.PPA_MDP;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class PpaMdpApplicationTests {
    @LocalServerPort
    int porta;

    private final ObjectMapper json = new ObjectMapper();

    // Cliente HTTP com os mesmos passos da interface: cookie, token e login.
    private class Navegador {
        final HttpClient http = HttpClient.newHttpClient();
        String cookie;
        String token;
        String cabecalho;

        HttpResponse<String> enviar(String metodo, String caminho, String corpo, String formato) throws Exception {
            var pedido = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + porta + caminho));
            if (cookie != null) pedido.header("Cookie", cookie);
            if (token != null) pedido.header(cabecalho, token);
            if (formato != null) pedido.header("Content-Type", formato);
            pedido.method(metodo, corpo == null ? HttpRequest.BodyPublishers.noBody()
                                               : HttpRequest.BodyPublishers.ofString(corpo));
            var resposta = http.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
            resposta.headers().allValues("Set-Cookie").stream().filter(c -> c.startsWith("JSESSIONID="))
                    .findFirst().ifPresent(c -> cookie = c.split(";", 2)[0]);
            return resposta;
        }

        JsonNode requisitar(int status, String metodo, String caminho, Object corpo) throws Exception {
            var resposta = enviar(metodo, caminho, corpo == null ? null : json.writeValueAsString(corpo),
                    "application/json");
            assertEquals(status, resposta.statusCode(), metodo + " " + caminho + " " + resposta.body());
            return resposta.body().isBlank() ? null : json.readTree(resposta.body());
        }

        void preparar() throws Exception {
            var inicio = requisitar(200, "GET", "/sessao/inicio", null);
            token = inicio.get("csrf").asString();
            cabecalho = inicio.get("cabecalho").asString();
        }

        void entrar(String login) throws Exception {
            preparar();
            assertEquals(204, enviar("POST", "/sessao/entrar", "login=" + login + "&senha=RondaDemo123",
                    "application/x-www-form-urlencoded").statusCode());
            preparar();
        }
    }

    @Test
    void perfisLimitamConsultasEAlteracoes() throws Exception {
        var campo = new Navegador();
        campo.requisitar(401, "GET", "/vitimas", null);
        campo.entrar("campo");
        campo.requisitar(403, "GET", "/vitimas", null);
        campo.requisitar(403, "GET", "/usuarios", null);
        var agenda = campo.requisitar(200, "GET", "/campo/rondas", null);
        assertFalse(agenda.isEmpty());
        for (var r : agenda) assertEquals("DEMO-01", r.get("agente").get("matricula").asString());

        var comando = new Navegador();
        comando.entrar("comando");
        comando.requisitar(403, "GET", "/usuarios", null);
        var outra = comando.requisitar(200, "GET", "/rondas", null).valueStream()
                .filter(r -> "DEMO-02".equals(r.get("agente").get("matricula").asString())).findFirst().orElseThrow();
        var caminho = "/campo/rondas/" + outra.get("id").asLong();
        campo.requisitar(404, "GET", caminho + "/medidas", null);
        campo.requisitar(404, "PATCH", caminho + "/situacao?valor=CONCLUIDA", null);
        comando.token = null;
        comando.requisitar(403, "POST", "/vitimas", Map.of("nome", "Teste", "cpf", "00000000051"));
    }

    @Test
    void mapaRespeitaAsAtribuicoesEAtualizaAsCoordenadasSemAlterarORestante() throws Exception {
        var campo = new Navegador();
        campo.requisitar(401, "GET", "/mapa/pontos", null);
        campo.entrar("campo");
        campo.requisitar(403, "GET", "/mapa/pontos", null);

        var comando = new Navegador();
        comando.entrar("comando");
        var todas = comando.requisitar(200, "GET", "/rondas", null);
        var outra = todas.valueStream().filter(r -> "DEMO-02".equals(r.get("agente").get("matricula").asString()))
                .filter(r -> !r.get("latitude").isNull()).findFirst().orElseThrow();
        long idOutra = outra.get("id").asLong();
        var posicao = Map.of("latitude", -12.99, "longitude", -38.49);
        campo.requisitar(404, "PATCH", "/campo/rondas/" + idOutra + "/localizacao", posicao);
        var r = campo.requisitar(200, "GET", "/campo/rondas", null).valueStream()
                .filter(it -> "AGENDADA".equals(it.get("situacao").asString())).findFirst().orElseThrow();
        long id = r.get("id").asLong();
        String url = "/campo/rondas/" + id + "/localizacao";
        campo.requisitar(400, "PATCH", url, Map.of("latitude", 91, "longitude", 0));
        campo.requisitar(400, "PATCH", url, Map.of("latitude", 0));
        var salva = campo.requisitar(200, "PATCH", url, posicao);
        assertEquals(r.get("situacao"), salva.get("situacao"));
        assertEquals(r.get("vitima").get("id"), salva.get("vitima").get("id"));
        var pontos = campo.requisitar(200, "GET", "/campo/mapa/pontos", null);
        assertTrue(pontos.valueStream().anyMatch(p -> p.get("rondaId").asLong() == id &&
                p.get("latitude").asDouble() == -12.99 && p.get("longitude").asDouble() == -38.49));
        assertFalse(pontos.valueStream().anyMatch(p -> p.get("rondaId").asLong() == idOutra));
        assertTrue(comando.requisitar(200, "GET", "/mapa/pontos", null).valueStream()
                .anyMatch(p -> p.get("rondaId").asLong() == idOutra));
    }

    @Test
    void descumprimentoDaMesmaAssistidaGeraHistoricoERelatorio() throws Exception {
        var admin = new Navegador();
        admin.entrar("admin");
        var medida = admin.requisitar(200, "GET", "/medidas-protetivas", null).get(0);
        var agente = admin.requisitar(200, "GET", "/agentes/matricula/DEMO-01", null);
        var hoje = LocalDate.now().toString();
        var ronda = admin.requisitar(201, "POST", "/rondas", Map.of(
                "vitima", Map.of("id", medida.get("vitima").get("id").asLong()),
                "agente", Map.of("id", agente.get("id").asLong()), "dataHora", hoje + "T10:00:00"));
        String campo = "/campo/rondas/" + ronda.get("id").asLong();
        var operador = new Navegador();
        operador.entrar("campo");
        operador.requisitar(200, "PATCH", campo + "/situacao?valor=EM_ANDAMENTO", null);
        var o = operador.requisitar(201, "POST", campo + "/ocorrencias?medidaProtetivaId=" + medida.get("id").asLong(),
                Map.of("tipo", "DESCUMPRIMENTO_MEDIDA", "descricao", "Simulação de teste"));
        var historico = admin.requisitar(200, "GET", "/medidas-protetivas/" + medida.get("id").asLong() + "/descumprimentos", null);
        assertTrue(historico.valueStream().anyMatch(d -> d.get("ocorrencia").get("id").asLong() == o.get("id").asLong()));
        operador.requisitar(200, "PATCH", campo + "/situacao?valor=CONCLUIDA", null);
        admin.requisitar(400, "PUT", "/rondas/" + ronda.get("id").asLong(), Map.of("situacao", "AGENDADA"));
        var relatorio = admin.requisitar(200, "GET", "/relatorios/ocorrencias?inicio=" + hoje + "&fim=" + hoje, null);
        assertTrue(relatorio.get("porTipo").get("DESCUMPRIMENTO_MEDIDA").asLong() > 0);
    }

    @Test
    void medidaDeOutraAssistidaDesfazRegistroInteiro() throws Exception {
        var admin = new Navegador();
        admin.entrar("admin");
        var medida = admin.requisitar(200, "GET", "/medidas-protetivas", null).get(0);
        long assistida = medida.get("vitima").get("id").asLong();
        var outra = admin.requisitar(200, "GET", "/rondas", null).valueStream()
                .filter(r -> r.get("vitima").get("id").asLong() != assistida).findFirst().orElseThrow();
        long id = outra.get("id").asLong();
        String historico = "/ocorrencias/ronda/" + id;
        int antes = admin.requisitar(200, "GET", historico, null).size();
        admin.requisitar(400, "POST", "/ocorrencias?medidaProtetivaId=" + medida.get("id").asLong(),
                Map.of("ronda", Map.of("id", id), "tipo", "DESCUMPRIMENTO_MEDIDA", "descricao", "Teste de vínculo"));
        assertEquals(antes, admin.requisitar(200, "GET", historico, null).size());
    }

    @Test
    void relatorioIncluiODiaFinalSemContarAMeiaNoiteSeguinte() throws Exception {
        var admin = new Navegador();
        admin.entrar("admin");
        long ronda = admin.requisitar(200, "GET", "/rondas", null).get(0).get("id").asLong();
        for (String horario : new String[]{"2034-06-10T23:59:59.999999", "2034-06-11T00:00:00"}) {
            admin.requisitar(201, "POST", "/ocorrencias", Map.of("ronda", Map.of("id", ronda),
                    "descricao", "Teste da virada de dia", "tipo", "OUTRO", "dataHora", horario));
        }
        var resumo = admin.requisitar(200, "GET", "/relatorios/ocorrencias?inicio=2034-06-10&fim=2034-06-10", null);
        assertEquals(1, resumo.get("totalOcorrencias").asLong());
    }

    @Test
    void desativacaoBloqueiaSessaoAberta() throws Exception {
        var admin = new Navegador();
        admin.entrar("admin");
        var usuario = admin.requisitar(201, "POST", "/usuarios", Map.of(
                "login", "comando.teste", "perfil", "COMANDO", "senha", "RondaDemo123"));
        assertFalse(usuario.has("senhaHash"));
        var outraSessao = new Navegador();
        outraSessao.entrar("comando.teste");
        outraSessao.requisitar(200, "GET", "/rondas", null);
        admin.requisitar(200, "PATCH", "/usuarios/" + usuario.get("id").asLong() + "/ativo?valor=false", null);
        outraSessao.requisitar(403, "GET", "/rondas", null);
    }
}
