import { api, rotulos, momento, diaLocal, normalizar } from './api.js';
export const Ocorrencias = {
  data() {
    return { itens: [], busca: '', erro: '', carregando: true, rotulos, momento };
  },
  computed: {
    visiveis() {
      return this.itens.filter((o) =>
        normalizar([rotulos[o.tipo], o.ronda.vitima.nome, o.descricao].join(' ')).includes(
          normalizar(this.busca),
        ),
      );
    },
  },
  mounted() {
    this.carregar();
  },
  methods: {
    async carregar() {
      this.carregando = true;
      this.erro = '';
      try {
        this.itens = (await api('/ocorrencias')).sort((a, b) =>
          b.dataHora.localeCompare(a.dataHora),
        );
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.carregando = false;
      }
    },
  },
  template: `
  <section>
    <div class="cab-pagina">
      <div>
        <small class="sobrelinha">Atendimentos</small>
        <h1>Ocorrências</h1>
      </div>
      <a class="prim" href="#rondas">Abrir agenda <icone nome="seta" /></a>
    </div>
    <p class="muted">Para registrar uma ocorrência, abra a ronda correspondente na agenda.</p>
    <div class="cartao">
      <header class="cartao-cab">
        <h2>Histórico de ocorrências</h2>
        <busca v-model="busca" placeholder="Buscar no histórico" />
      </header>
      <p class="alerta" role="alert" v-if="erro">
        {{ erro }} <button class="link" @click="carregar">Recarregar</button>
      </p>
      <p class="vazio" v-if="carregando">Carregando…</p>
      <div v-else-if="visiveis.length" class="tabela">
        <table>
          <thead>
            <tr>
              <th>Ocorrência</th>
              <th>Assistida / ronda</th>
              <th>Registro</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in visiveis" :key="o.id">
              <td>
                <b>{{ rotulos[o.tipo] }}</b
                ><small>{{ momento(o.dataHora) }}</small>
              </td>
              <td>
                {{ o.ronda.vitima.nome }}<small>Ronda #{{ o.ronda.id }}</small>
              </td>
              <td class="descricao">{{ o.descricao }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-else class="vazio">Nenhuma ocorrência encontrada.</p>
    </div>
  </section>
  `,
};
export const Relatorios = {
  data() {
    const hoje = new Date();
    return {
      inicio: diaLocal(new Date(hoje.getFullYear(), hoje.getMonth(), 1)),
      fim: diaLocal(),
      agentes: [],
      oc: null,
      erro: '',
      carregando: false,
      exportando: false,
      rotulos,
    };
  },
  mounted() {
    this.gerar();
  },
  methods: {
    async baixar() {
      if (!this.oc || this.exportando || this.inicio !== this.oc.inicio || this.fim !== this.oc.fim) return;
      this.exportando = true;
      this.erro = '';
      try {
        const { baixarRelatorio } = await import('./pdf-relatorio.js');
        await baixarRelatorio(this.oc, this.agentes);
      } catch (e) {
        this.erro = 'Não foi possível gerar o PDF. ' + e.message;
      } finally {
        this.exportando = false;
      }
    },
    async gerar() {
      if (this.carregando) return;
      this.carregando = true;
      this.erro = '';
      this.oc = null;
      try {
        const q = '?' + new URLSearchParams({ inicio: this.inicio, fim: this.fim });
        [this.oc, this.agentes] = await Promise.all([
          api('/relatorios/ocorrencias' + q),
          api('/relatorios/agentes' + q),
        ]);
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.carregando = false;
      }
    },
  },
  template: `
  <section>
    <div class="cab-pagina">
      <div>
        <small class="sobrelinha">Indicadores de atendimento</small>
        <h1>Relatórios</h1>
      </div>
      <button type="button" class="sec" v-if="oc" @click="baixar"
        :disabled="exportando || inicio !== oc.inicio || fim !== oc.fim">
        <icone nome="relatorios" />{{ exportando ? 'Preparando PDF…' : 'Baixar PDF' }}
      </button>
    </div>
    <form class="cartao filtros" @submit.prevent="gerar">
      <label>Data inicial<input type="date" required v-model="inicio" :max="fim" /></label
      ><label>Data final<input type="date" required v-model="fim" :min="inicio" /></label>
      <button class="prim" :disabled="carregando || exportando">
        {{ carregando ? "Consultando…" : "Gerar relatório" }}
      </button>
    </form>
    <p class="muted" v-if="oc && (inicio !== oc.inicio || fim !== oc.fim)">Gere o relatório do novo período para habilitar a exportação.</p>
    <p role="alert" class="alerta" v-if="erro">{{ erro }}</p>
    <template v-if="oc"
      ><div class="cartao">
        <header class="cartao-cab">
          <h2>Ocorrências por tipo</h2>
          <strong>{{ oc.totalOcorrencias }} no período</strong>
        </header>
        <div class="distribuicao">
          <div v-for="(total, tipo) in oc.porTipo">
            <span>{{ rotulos[tipo] }}</span>
            <div class="trilho">
              <i
                :style="{
                  width: (oc.totalOcorrencias ? (100 * total) / oc.totalOcorrencias : 0) + '%',
                }"
              ></i>
            </div>
            <b>{{ total }}</b>
          </div>
        </div>
      </div>
      <div class="cartao">
        <header class="cartao-cab"><h2>Atividade por agente</h2></header>
        <div class="tabela" v-if="agentes.length">
          <table>
            <thead>
              <tr>
                <th>Agente</th>
                <th>Rondas</th>
                <th>Concluídas</th>
                <th>Preventivas</th>
                <th>Ocorrências</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="a in agentes" :key="a.agenteId">
                <td>
                  <b>{{ a.nome }}</b
                  ><small>{{ a.matricula }}</small>
                </td>
                <td>{{ a.totalRondas }}</td>
                <td>{{ a.rondasConcluidas }}</td>
                <td>{{ a.visitasPreventivas }}</td>
                <td>{{ a.ocorrenciasRegistradas }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <p class="vazio" v-else>Nenhum agente cadastrado.</p>
      </div></template
    >
  </section>
  `,
};
