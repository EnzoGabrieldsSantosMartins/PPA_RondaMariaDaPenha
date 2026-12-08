import { createApp, defineAsyncComponent } from '../vendor/vue.esm-browser.prod.js';
import { api, prepararSessao, rotulos, dataExtensa } from './api.js';
import { Icone, Modal, Selo, Busca } from './componentes.js';
import Rondas from './rondas.js';
import Cadastros from './cadastros.js';
import { Ocorrencias, Relatorios } from './registros.js';

const menu = [
  { id: 'painel', nome: 'Painel', ico: 'painel' },
  { id: 'rondas', nome: 'Agenda de rondas', ico: 'rondas' },
  { id: 'mapa', nome: 'Mapa de rondas', ico: 'local' },
  { id: 'agressores', nome: 'Agressores', ico: 'alvo' },
  { id: 'cadastros', nome: 'Cadastros', ico: 'pessoas' },
  { id: 'medidas', nome: 'Medidas protetivas', ico: 'medidas' },
  { id: 'ocorrencias', nome: 'Ocorrências', ico: 'ocorrencias' },
  { id: 'relatorios', nome: 'Relatórios', ico: 'relatorios' },
  { id: 'usuarios', nome: 'Contas de acesso', ico: 'usuarios' },
];

const app = createApp({
  components: { Rondas, Cadastros, Ocorrencias, Relatorios, Mapa: defineAsyncComponent(() => import('./mapa.js')) },
  data() {
    return {
      usuario: null,
      demo: false,
      iniciando: true,
      conectado: false,
      ocupado: false,
      erro: '',
      login: '',
      senha: '',
      verSenha: false,
      secao: 'painel',
      aberto: false,
      notificacao: '',
      timer: null,
      rotulos,
      dataExtensa,
    };
  },
  computed: {
    nav() {
      return menu.filter((m) =>
        this.usuario?.perfil === 'AGENTE'
          ? ['painel', 'rondas', 'mapa'].includes(m.id)
          : m.id !== 'usuarios' || this.usuario?.perfil === 'ADMINISTRADOR',
      );
    },
    titulo() {
      return this.nav.find((m) => m.id === this.secao)?.nome || 'Painel';
    },
  },
  mounted() {
    window.addEventListener('hashchange', this.rota);
    window.addEventListener('sessao-encerrada', this.expirou);
    window.addEventListener('keydown', (e) => { if (e.key === 'Escape') this.aberto = false; });
    this.iniciar();
  },
  methods: {
    async iniciar() {
      this.iniciando = true;
      this.erro = '';
      this.conectado = false;
      try {
        this.demo = (await prepararSessao()).demo;
        this.conectado = true;
        try {
          this.usuario = await api('/sessao/eu');
        } catch (e) {
          if (e.status !== 401 && e.status !== 403) throw e;
        }
        this.rota();
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.iniciando = false;
      }
    },
    rota() {
      const id = location.hash.slice(1);
      this.secao = this.nav.some((m) => m.id === id) ? id : 'painel';
      this.aberto = false;
      document.title = this.titulo + ' · Ronda Maria da Penha';
    },
    async entrar() {
      if (this.ocupado) return;
      this.ocupado = true;
      this.erro = '';
      try {
        await prepararSessao();
        await api('/sessao/entrar', {
          method: 'POST',
          body: new URLSearchParams({ login: this.login, senha: this.senha }),
        });
        await prepararSessao();
        this.usuario = await api('/sessao/eu');
        this.senha = '';
        this.verSenha = false;
        this.rota();
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.ocupado = false;
      }
    },
    async sair() {
      if (this.ocupado) return;
      this.ocupado = true;
      try {
        await api('/sessao/sair', { method: 'POST' });
        this.usuario = null;
        this.senha = '';
        this.login = '';
        this.erro = '';
        this.notificacao = '';
        location.hash = '';
        await this.iniciar();
      } catch (e) {
        this.aviso(e.message);
      } finally {
        this.ocupado = false;
      }
    },
    expirou() {
      this.usuario = null;
      this.erro = 'Sua sessão terminou. Entre novamente.';
      this.notificacao = '';
    },
    aviso(msg) {
      clearTimeout(this.timer);
      this.notificacao = msg;
      this.timer = setTimeout(() => (this.notificacao = ''), 4200);
    },
  },
  template: `
  <main class="inicial" v-if="iniciando">Carregando a central de rondas…</main>
  <main v-else-if="!usuario" class="entrada">
    <section class="entrada-marca">
      <div class="assinatura"><img src="/marca.svg" alt="" /><b>Ronda Maria da Penha</b></div>
      <div class="entrada-titulo">
        <small class="sobrelinha">PROJETO PPA · IFBA</small>
        <h1>Central de<br />rondas<span>.</span></h1>
        <p>Planejamento de visitas preventivas e registro dos atendimentos à mulher.</p>
      </div>
      <footer>Instituto Federal da Bahia</footer>
    </section>
    <section class="entrada-form">
      <div>
        <small class="sobrelinha">Acesso à central</small>
        <h2>Entrar no sistema</h2>
        <form class="login-form" @submit.prevent="entrar">
          <label
            >Login<input v-model="login" required autocomplete="username" placeholder="Seu login"
          /></label>
          <label
            >Senha<input
              :type="verSenha ? 'text' : 'password'"
              v-model="senha"
              required
              autocomplete="current-password"
              placeholder="Sua senha"
          /></label>
          <button type="button" class="link ver-senha" :aria-pressed="verSenha" @click="verSenha = !verSenha">
            {{ verSenha ? "Ocultar senha" : "Mostrar senha" }}
          </button>
          <p class="alerta" role="alert" v-if="erro">{{ erro }}</p>
          <button class="prim" :disabled="ocupado || !conectado">
            {{ ocupado ? "Entrando…" : "Entrar" }} <icone nome="seta" :tamanho="16" />
          </button>
        </form>
        <button class="link" v-if="!conectado" @click="iniciar">Tentar conexão novamente</button>
        <div class="demo-info" v-if="demo">
          <b>Demonstração acadêmica</b>
          <p>
            Dados fictícios, restaurados ao reiniciar. Use o login <strong>admin</strong> e a senha
            <strong>RondaDemo123</strong>.
          </p>
          <button
            class="link"
            @click="
              login = 'admin';
              senha = 'RondaDemo123';
              entrar();
            "
            :disabled="ocupado"
          >
            Entrar na demonstração <icone nome="seta" :tamanho="13" />
          </button>
        </div>
      </div>
    </section>
  </main>
  <div class="layout" v-else>
    <button
      class="fundo-menu"
      v-if="aberto"
      aria-label="Fechar menu"
      @click="aberto = false"
    ></button>
    <aside :class="{ aberto }">
      <div class="assinatura">
        <img src="/marca.svg" alt="" />
        <div><b>Ronda</b><small>Maria da Penha</small></div>
      </div>
      <nav aria-label="Menu principal">
        <a
          v-for="m in nav"
          :href="'#' + m.id"
          @click="aberto = false"
          :aria-current="secao === m.id ? 'page' : undefined"
          :class="{ atual: secao === m.id }"
          ><icone :nome="m.ico" />{{ m.nome }}</a
        >
      </nav>
      <div class="rodape-menu">
        <small>IFBA · Projeto PPA</small><b v-if="demo">Ambiente de demonstração</b>
      </div>
    </aside>
    <main class="conteudo">
      <header class="topo">
        <div class="caminho">
          <button
            class="menu-btn icone-btn"
            aria-label="Menu principal"
            :aria-expanded="aberto"
            @click="aberto = !aberto"
          >
            <icone nome="menu" />
          </button>
          <span>Central de rondas</span><icone nome="seta" :tamanho="12" /><b>{{ titulo }}</b>
        </div>
        <div class="perfil">
          <span class="avatar">{{ usuario.login[0].toUpperCase() }}</span>
          <div>
            <b>{{ usuario.login }}</b
            ><small>{{ rotulos[usuario.perfil] }}</small>
          </div>
          <button
            class="icone-btn"
            @click="sair"
            :disabled="ocupado"
            aria-label="Sair da conta"
            title="Sair da conta"
          >
            <icone nome="sair" />
          </button>
        </div>
      </header>
      <div class="miolo">
        <div class="data-topo"><span class="ponto"></span>{{ dataExtensa() }}</div>
        <rondas
          v-if="['painel', 'rondas'].includes(secao)"
          :key="secao"
          :modo="secao"
          :perfil="usuario.perfil"
          @aviso="aviso"
        />
        <mapa v-else-if="secao === 'mapa'" :perfil="usuario.perfil" />
        <cadastros
          v-else-if="['medidas', 'cadastros', 'agressores', 'usuarios'].includes(secao)"
          :key="secao"
          :secao="secao"
          :login="usuario.login"
          @aviso="aviso"
        />
        <ocorrencias v-else-if="secao === 'ocorrencias'" /><relatorios
          v-else-if="secao === 'relatorios'"
        />
      </div>
    </main>
    <div role="status" class="toast" v-if="notificacao">
      <icone nome="check" />{{ notificacao }}
    </div>
  </div>
  `,
});
for (const [nome, componente] of Object.entries({ Icone, Modal, Selo, Busca }))
  app.component(nome, componente);
app.mount('#app');
