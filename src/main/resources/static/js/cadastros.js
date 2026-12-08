import { api, rotulos, dataBR, momento, normalizar, vigente } from './api.js';
import { secoes } from './esquemas.js';
import Formulario from './formulario.js';

export default {
  props: ['secao', 'login'],
  emits: ['aviso'],
  components: { Formulario },
  data() {
    return {
      rotulos,
      dataBR,
      momento,
      vigente,
      aba: 'vitimas',
      itens: [],
      listas: {},
      busca: '',
      erro: '',
      erroForm: '',
      carregando: true,
      ocupado: false,
      form: false,
      edicao: null,
      detalhe: null,
      historico: [],
      exclusao: null,
      versao: 0,
    };
  },
  computed: {
    chave() {
      return this.secao === 'cadastros' ? this.aba : this.secao;
    },
    esquema() {
      return secoes[this.chave];
    },
    visiveis() {
      return this.itens.filter((i) =>
        normalizar(
          [i.nome, i.login, i.matricula, i.tipo, i.vitima?.nome, i.agressor?.nome].join(' '),
        ).includes(normalizar(this.busca)),
      );
    },
    pessoas() {
      return ['vitimas', 'agressores', 'agentes'].includes(this.chave);
    },
    nova() {
      return {
        vitimas: 'Cadastrar assistida',
        agressores: 'Cadastrar agressor',
        agentes: 'Cadastrar agente',
        medidas: 'Cadastrar medida',
        usuarios: 'Criar conta',
      }[this.chave];
    },
  },
  mounted() {
    this.carregar();
  },
  methods: {
    trocar(aba) {
      this.aba = aba;
      this.busca = '';
      this.carregar();
    },
    async carregar() {
      const versao = ++this.versao;
      this.carregando = true;
      this.erro = '';
      try {
        const itens = await api(this.esquema.caminho);
        if (versao === this.versao) this.itens = itens.sort((a, b) => b.id - a.id);
      } catch (e) {
        if (versao === this.versao) {
          this.itens = [];
          this.erro = e.message;
        }
      } finally {
        if (versao === this.versao) this.carregando = false;
      }
    },
    async abrir(item = null) {
      this.erroForm = '';
      this.erro = '';
      try {
        const chaves = this.esquema.campos.filter((c) => c.lista).map((c) => c.lista);
        const listas = await Promise.all(chaves.map((k) => api(secoes[k].caminho)));
        this.listas = Object.fromEntries(chaves.map((k, i) => [k, listas[i]]));
        this.edicao = item;
        this.form = true;
      } catch (e) {
        this.erro = e.message;
      }
    },
    async salvar(dados) {
      if (this.ocupado) return;
      this.ocupado = true;
      this.erroForm = '';
      try {
        const caminho = this.esquema.caminho + (this.edicao ? '/' + this.edicao.id : '');
        await api(caminho, { method: this.edicao ? 'PUT' : 'POST', body: dados });
        this.form = false;
        this.$emit('aviso', 'Registro salvo.');
        await this.carregar();
      } catch (e) {
        this.erroForm = e.message;
      } finally {
        this.ocupado = false;
      }
    },
    async detalhes(item) {
      this.erro = '';
      try {
        this.historico = [];
        if (this.chave === 'medidas')
          this.historico = await api('/medidas-protetivas/' + item.id + '/descumprimentos');
        if (this.chave === 'agressores')
          this.historico = (await api('/agressores/' + item.id + '/situacao')).medidas;
        if (this.chave === 'vitimas') this.historico = await api('/rondas/vitima/' + item.id);
        if (this.chave === 'agentes') this.historico = await api('/rondas/agente/' + item.id);
        this.detalhe = item;
      } catch (e) {
        this.erro = e.message;
      }
    },
    async ativar(item) {
      if (this.ocupado) return;
      this.ocupado = true;
      try {
        await api('/usuarios/' + item.id + '/ativo?valor=' + !item.ativo, { method: 'PATCH' });
        await this.carregar();
        this.$emit('aviso', 'Acesso atualizado.');
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.ocupado = false;
      }
    },
    async excluir() {
      if (this.ocupado) return;
      this.ocupado = true;
      this.erroForm = '';
      try {
        await api(this.esquema.caminho + '/' + this.exclusao.id, { method: 'DELETE' });
        this.exclusao = null;
        this.detalhe = null;
        await this.carregar();
        this.$emit('aviso', 'Registro excluído.');
      } catch (e) {
        this.erroForm = e.message;
      } finally {
        this.ocupado = false;
      }
    },
    valor(i, c) {
      const v = i[c.id];
      if (v == null || v === '') return '—';
      if (c.lista) return v.nome ?? v;
      if (c.tipo === 'date') return dataBR(v);
      return rotulos[v] || v;
    },
    tituloHistorico() {
      return this.chave === 'medidas'
        ? 'Descumprimentos registrados'
        : this.chave === 'agressores'
          ? 'Medidas vinculadas'
          : 'Rondas vinculadas';
    },
  },
  template: `
  <section>
    <div class="cab-pagina">
      <div>
        <small class="sobrelinha">{{
          secao === "usuarios" ? "Administração" : "Acompanhamento"
        }}</small>
        <h1>{{ secao === "cadastros" ? "Cadastros" : esquema.titulo }}</h1>
      </div>
      <button class="prim" @click="abrir()"><icone nome="mais" />{{ nova }}</button>
    </div>
    <nav class="abas" aria-label="Tipo de cadastro" v-if="secao === 'cadastros'">
      <button
        v-for="(v, k) in { vitimas: 'Assistidas', agressores: 'Agressores', agentes: 'Agentes' }"
        :class="{ ativa: aba === k }"
        :aria-pressed="aba === k"
        @click="trocar(k)"
      >
        {{ v }}
      </button>
    </nav>
    <p class="alerta" role="alert" v-if="erro">
      {{ erro }} <button class="link" @click="carregar">Recarregar</button>
    </p>
    <div class="cartao">
      <header class="cartao-cab">
        <h2>{{ esquema.titulo }}</h2>
        <busca v-model="busca" placeholder="Buscar registro" />
      </header>
      <p class="vazio" v-if="carregando">Carregando…</p>
      <div class="tabela" v-else-if="visiveis.length">
        <table>
          <thead>
            <tr>
              <th>{{ pessoas ? "Nome" : chave === "medidas" ? "Medida" : "Login" }}</th>
              <th>
                {{
                  chave === "agentes"
                    ? "Matrícula"
                    : pessoas
                      ? "Registro"
                      : chave === "medidas"
                        ? "Assistida"
                        : "Perfil"
                }}
              </th>
              <th>
                {{
                  chave === "agentes"
                    ? "Posto"
                    : pessoas
                      ? "Contato"
                      : chave === "medidas"
                        ? "Vigência hoje"
                        : "Acesso"
                }}
              </th>
              <th><span class="sr">Ações</span></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="i in visiveis" :key="i.id">
              <td>
                <b>{{ i.nome || i.tipo || i.login }}</b>
              </td>
              <td>
                {{
                  chave === "agentes"
                    ? i.matricula
                    : pessoas
                      ? "#" + i.id
                      : chave === "medidas"
                        ? i.vitima.nome
                        : rotulos[i.perfil]
                }}
              </td>
              <td v-if="pessoas">{{ chave === "agentes" ? i.posto || "—" : i.telefone || "—" }}</td>
              <td v-else-if="chave === 'medidas'">
                {{ vigente(i) ? "Vigente" : "Fora de vigência"
                }}<small>{{ rotulos[i.status] }}</small>
              </td>
              <td v-else>{{ i.ativo ? "Ativo" : "Inativo" }}</td>
              <td>
                <div class="acoes-linha">
                  <button v-if="chave !== 'usuarios'" class="link" @click="detalhes(i)">
                    Consultar
                  </button>
                  <button
                    v-if="chave !== 'usuarios'"
                    class="icone-btn"
                    @click="abrir(i)"
                    :aria-label="'Editar registro ' + i.id"
                  >
                    <icone nome="editar" :tamanho="16" />
                  </button>
                  <button
                    v-if="chave === 'usuarios' && i.login !== login"
                    class="link"
                    :disabled="ocupado"
                    @click="ativar(i)"
                  >
                    {{ i.ativo ? "Desativar" : "Ativar" }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <p class="vazio" v-else>Nenhum registro encontrado.</p>
    </div>
    <modal
      v-if="form"
      :titulo="edicao ? 'Editar ' + esquema.singular : nova"
      :ocupado="ocupado"
      @fechar="form = false"
    >
      <formulario
        :campos="esquema.campos"
        :listas="listas"
        :registro="edicao"
        :ocupado="ocupado"
        :erro="erroForm"
        @cancelar="form = false"
        @salvar="salvar"
    /></modal>
    <modal
      v-if="detalhe && !exclusao"
      :titulo="detalhe.nome || detalhe.tipo"
      @fechar="detalhe = null"
    >
      <dl class="dados">
        <template v-for="c in esquema.campos" :key="c.id"
          ><dt>{{ c.nome }}</dt>
          <dd>{{ valor(detalhe, c) }}</dd></template
        >
      </dl>
      <h4>{{ tituloHistorico() }}</h4>
      <p class="muted" v-if="!historico.length">Nenhum registro vinculado.</p>
      <div class="registro" v-for="r in historico" :key="r.id">
        <b>{{ rotulos[r.tipo] || r.tipo || r.descricao || "Descumprimento" }}</b>
        <small
          >{{ r.dataHora ? momento(r.dataHora) : dataBR(r.dataInicio) }}
          {{ r.situacao ? " · " + rotulos[r.situacao] : "" }}</small
        >
      </div>
      <footer class="acoes">
        <button
          class="perigo"
          @click="
            exclusao = detalhe;
            erroForm = '';
          "
        >
          Excluir registro</button
        ><button class="sec" @click="detalhe = null">Fechar</button>
      </footer></modal
    >
    <modal v-if="exclusao" titulo="Excluir registro?" :ocupado="ocupado" @fechar="exclusao = null"
      ><p>
        Confirme a exclusão de <b>{{ exclusao.nome || exclusao.tipo }}</b
        >.
      </p>
      <p class="alerta" role="alert" v-if="erroForm">{{ erroForm }}</p>
      <div class="acoes">
        <button class="sec" :disabled="ocupado" @click="exclusao = null">Voltar</button
        ><button class="perigo" :disabled="ocupado" @click="excluir">Confirmar exclusão</button>
      </div></modal
    >
  </section>
  `,
};
