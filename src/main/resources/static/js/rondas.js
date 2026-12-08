import {
  api,
  rotulos,
  hora,
  dataBR,
  momento,
  diaLocal,
  normalizar,
  tiposOcorrencia,
  vigente,
} from './api.js';
import { camposRonda } from './esquemas.js';
import Formulario from './formulario.js';

import Coordenadas from './coordenadas.js';

const DetalheRonda = {
  components: { Coordenadas },
  props: ['ronda', 'campo'],
  emits: ['fechar', 'mudou'],
  data() {
    return {
      rotulos,
      momento,
      vigente,
      medidas: [],
      ocorrencias: [],
      carregando: true,
      erro: '',
      ocupado: false,
      registrar: false,
      tipo: 'OUTRO',
      descricao: '',
      medida: '',
      situacao: this.ronda.situacao,
      localSalvo: { latitude: this.ronda.latitude, longitude: this.ronda.longitude },
      pontoRonda: {}, pontoOcorrencia: { latitude: null, longitude: null },
      confirmando: '', editandoLocal: false, buscandoRonda: false, buscandoOcorrencia: false,
    };
  },
  computed: {
    prefixo() {
      return this.campo ? '/campo/rondas/' + this.ronda.id : '/rondas/' + this.ronda.id;
    },
    finalizada() {
      return ['CONCLUIDA', 'CANCELADA'].includes(this.situacao);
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
        [this.medidas, this.ocorrencias] = await Promise.all([
          api(
            this.campo
              ? this.prefixo + '/medidas'
              : '/medidas-protetivas/vitima/' + this.ronda.vitima.id,
          ),
          api(this.campo ? this.prefixo + '/ocorrencias' : '/ocorrencias/ronda/' + this.ronda.id),
        ]);
        this.ocorrencias.sort((a, b) => b.dataHora.localeCompare(a.dataHora));
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.carregando = false;
      }
    },
    async alterar(nova) {
      if (this.ocupado) return;
      this.ocupado = true;
      this.erro = '';
      try {
        const r = await api(this.prefixo + '/situacao?valor=' + nova, { method: 'PATCH' });
        this.situacao = r.situacao;
        this.confirmando = '';
        this.$emit('mudou', 'Situação da ronda atualizada.');
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.ocupado = false;
      }
    },
    async salvarLocal() {
      if (this.ocupado || this.buscandoRonda) return;
      this.ocupado = true;
      this.erro = '';
      try {
        const r = await api(this.prefixo + '/localizacao', { method: 'PATCH', body: this.pontoRonda });
        this.localSalvo = { latitude: r.latitude, longitude: r.longitude };
        this.editandoLocal = false;
        this.$emit('mudou', 'Localização da ronda salva.');
      } catch (e) { this.erro = e.message; }
      finally { this.ocupado = false; }
    },
    async salvar() {
      if (this.ocupado || this.buscandoOcorrencia) return;
      this.ocupado = true;
      this.erro = '';
      const descumprimento = this.tipo === 'DESCUMPRIMENTO_MEDIDA';
      const recurso = this.campo ? this.prefixo + '/ocorrencias' : '/ocorrencias';
      const url = recurso + (descumprimento ? '?medidaProtetivaId=' + Number(this.medida) : '');
      try {
        await api(url, {
          method: 'POST',
          body: { ronda: { id: this.ronda.id }, tipo: this.tipo, descricao: this.descricao.trim(), ...this.pontoOcorrencia },
        });
        this.registrar = false;
        this.descricao = '';
        this.tipo = 'OUTRO';
        this.medida = '';
        this.$emit('mudou', 'Ocorrência registrada.');
        await this.carregar();
      } catch (e) {
        this.erro = e.message;
      } finally {
        this.ocupado = false;
      }
    },
  },
  setup() {
    return { tiposOcorrencia };
  },
  template: `
  <modal :titulo="'Ronda #' + ronda.id" :ocupado="ocupado" @fechar="$emit('fechar')">
    <div class="linha">
      <h3>{{ ronda.vitima.nome }}</h3>
      <selo :valor="situacao" />
    </div>
    <dl class="dados">
      <dt>Data e horário</dt>
      <dd>{{ momento(ronda.dataHora) }}</dd>
      <dt>Tipo</dt>
      <dd>{{ rotulos[ronda.tipo] }}</dd>
      <dt>Agente responsável</dt>
      <dd>{{ ronda.agente.nome }}</dd>
      <dt>Local</dt>
      <dd>{{ ronda.local || "Não informado" }}</dd>
      <template v-if="ronda.observacoes"
        ><dt>Observações</dt>
        <dd>{{ ronda.observacoes }}</dd></template
      >
    </dl>
    <p v-if="localSalvo.latitude != null && localSalvo.longitude != null" class="muted">
      Coordenadas da ronda: {{ localSalvo.latitude }}, {{ localSalvo.longitude }}
    </p>
    <button v-if="!finalizada && !editandoLocal" class="link" @click="pontoRonda = {...localSalvo}; editandoLocal = true">
      <icone nome="local"/> Registrar localização da ronda
    </button>
    <form v-if="editandoLocal && !finalizada" @submit.prevent="salvarLocal">
      <coordenadas v-model:latitude="pontoRonda.latitude" v-model:longitude="pontoRonda.longitude"
        :obrigatorio="true" @buscando="buscandoRonda = $event" />
      <div class="acoes"><button type="button" class="sec" :disabled="ocupado" @click="editandoLocal = false">Voltar</button>
        <button class="prim" :disabled="ocupado || buscandoRonda">Salvar localização</button></div>
    </form>
    <div class="acoes esquerda" v-if="!finalizada && !editandoLocal">
      <button
        class="prim"
        v-if="situacao === 'AGENDADA'"
        :disabled="ocupado"
        @click="alterar('EM_ANDAMENTO')"
      >
        Iniciar ronda
      </button>
      <button v-else class="prim" :disabled="ocupado" @click="confirmando = 'CONCLUIDA'">
        Concluir ronda
      </button>
      <button class="sec" :disabled="ocupado" @click="confirmando = 'CANCELADA'">Cancelar ronda</button>
    </div>
    <div class="confirmacao" role="alert" v-if="confirmando && !finalizada">
      <p>{{ confirmando === 'CANCELADA' ? 'Cancelar' : 'Concluir' }} esta ronda? Essa ação encerra o atendimento.</p>
      <button class="sec" :disabled="ocupado" @click="confirmando = ''">Voltar</button>
      <button :class="confirmando === 'CANCELADA' ? 'perigo' : 'prim'" :disabled="ocupado" @click="alterar(confirmando)">Confirmar</button>
    </div>
    <p v-if="carregando" role="status">Carregando o atendimento…</p>
    <template v-else
      ><h4>Medidas da assistida</h4>
      <p class="muted" v-if="!medidas.length">Nenhuma medida registrada.</p>
      <div class="registro" v-for="m in medidas">
        <b>{{ m.tipo }}</b
        ><small
          >{{ vigente(m) ? "Vigente hoje" : "Fora de vigência" }} · {{ rotulos[m.status] }}</small
        >
      </div>
      <div class="linha divisor">
        <h4>Ocorrências da ronda</h4>
        <button v-if="!registrar" class="link" @click="pontoOcorrencia = {latitude: null, longitude: null}; registrar = true">
          Registrar ocorrência
        </button>
      </div>
      <form class="bloco-form" v-if="registrar" @submit.prevent="salvar">
        <label
          >Tipo de ocorrência<select v-model="tipo">
            <option v-for="t in tiposOcorrencia" :value="t">{{ rotulos[t] }}</option>
          </select></label
        >
        <label v-if="tipo === 'DESCUMPRIMENTO_MEDIDA'"
          >Medida relacionada<select required v-model="medida">
            <option value="">Selecione a medida</option>
            <option v-for="m in medidas" :value="m.id">#{{ m.id }} · {{ m.tipo }}</option>
          </select></label
        >
        <label>Descrição<textarea required rows="3" v-model="descricao"></textarea></label>
        <coordenadas v-model:latitude="pontoOcorrencia.latitude" v-model:longitude="pontoOcorrencia.longitude"
          @buscando="buscandoOcorrencia = $event" />
        <div class="acoes">
          <button type="button" class="sec" :disabled="ocupado" @click="registrar = false">
            Voltar</button
          ><button class="prim" :disabled="ocupado || buscandoOcorrencia">Salvar ocorrência</button>
        </div>
      </form>
      <p class="muted" v-if="!ocorrencias.length && !registrar">
        Nenhuma ocorrência registrada nesta ronda.
      </p>
      <div v-for="o in ocorrencias" :key="o.id" class="registro">
        <b>{{ rotulos[o.tipo] }}</b
        ><small>{{ momento(o.dataHora) }}</small>
        <p>{{ o.descricao }}</p>
      </div></template
    >
    <p role="alert" class="alerta" v-if="erro">
      {{ erro }} <button class="link" @click="carregar">Recarregar</button>
    </p>
  </modal>
  `,
};

export default {
  components: { Formulario, DetalheRonda },
  props: ['modo', 'perfil'],
  emits: ['aviso'],
  data() {
    return {
      rotulos,
      hora,
      dataBR,
      momento,
      diaLocal,
      camposRonda,
      rondas: [],
      ocupado: false,
      carregando: true,
      erro: '',
      erroForm: '',
      busca: '',
      filtro: '',
      dia: '',
      detalhe: null,
      form: false,
      edicao: null,
      listas: {},
      carregamento: 0,
    };
  },
  computed: {
    campo() {
      return this.perfil === 'AGENTE';
    },
    painel() {
      return this.modo === 'painel';
    },
    dias() {
      return this.rondas.filter((r) => r.dataHora.slice(0, 10) === diaLocal());
    },
    pendentes() {
      return this.rondas
        .filter((r) => r.dataHora.slice(0, 10) < diaLocal() && ['AGENDADA', 'EM_ANDAMENTO'].includes(r.situacao))
        .sort((a, b) => a.dataHora.localeCompare(b.dataHora));
    },
    visiveis() {
      const fonte = this.painel ? this.dias : this.rondas;
      return fonte
        .filter(
          (r) =>
            (!this.filtro || r.situacao === this.filtro) &&
            (!this.dia || r.dataHora.startsWith(this.dia)) &&
            normalizar([r.vitima.nome, r.agente.nome, r.local, r.id].join(' ')).includes(
              normalizar(this.busca),
            ),
        )
        .sort((a, b) => a.dataHora.localeCompare(b.dataHora) || a.id - b.id);
    },
    resumo() {
      return [
        { nome: 'Rondas de hoje', valor: this.dias.length, ico: 'rondas', tom: 'lilas' },
        {
          nome: 'Em andamento',
          valor: this.dias.filter((r) => r.situacao === 'EM_ANDAMENTO').length,
          ico: 'relogio',
          tom: 'ouro',
        },
        {
          nome: 'Visitas preventivas',
          valor: this.dias.filter((r) => r.tipo === 'VISITA_PREVENTIVA').length,
          ico: 'medidas',
          tom: 'verde',
        },
        {
          nome: 'Concluídas hoje',
          valor: this.dias.filter((r) => r.situacao === 'CONCLUIDA').length,
          ico: 'check',
          tom: 'azul',
        },
      ];
    },
  },
  mounted() {
    this.carregar();
  },
  methods: {
    async carregar() {
      const versao = ++this.carregamento;
      if (!this.rondas.length) this.carregando = true;
      try {
        const dados = await api(this.campo ? '/campo/rondas' : '/rondas');
        if (versao === this.carregamento) {
          this.rondas = dados;
          this.erro = '';
        }
      } catch (e) {
        if (versao === this.carregamento) this.erro = e.message;
      } finally {
        if (versao === this.carregamento) this.carregando = false;
      }
    },
    async abrirForm(r = null) {
      this.edicao = r;
      this.erroForm = '';
      this.erro = '';
      try {
        const [vitimas, agentes] = await Promise.all([api('/vitimas'), api('/agentes')]);
        this.listas = { vitimas, agentes };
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
        await api(this.edicao ? '/rondas/' + this.edicao.id : '/rondas', {
          method: this.edicao ? 'PUT' : 'POST',
          body: dados,
        });
        this.form = false;
        this.$emit('aviso', this.edicao ? 'Ronda atualizada.' : 'Ronda agendada.');
        await this.carregar();
      } catch (e) {
        this.erroForm = e.message;
      } finally {
        this.ocupado = false;
      }
    },
    mudou(msg) {
      this.$emit('aviso', msg);
      this.carregar();
    },
  },
  template: `
  <section>
    <div class="cab-pagina">
      <div>
        <small class="sobrelinha">{{
          campo ? "Atendimento em campo" : "Central de acompanhamento"
        }}</small>
        <h1>{{ painel ? "Painel de rondas" : campo ? "Minhas rondas" : "Agenda de rondas" }}</h1>
      </div>
      <button class="prim" v-if="!campo" @click="abrirForm()">
        <icone nome="mais" /> Agendar ronda
      </button>
    </div>
    <p role="alert" class="alerta" v-if="erro">
      {{ erro }} <button class="link" @click="carregar">Tentar novamente</button>
    </p>
    <p role="status" v-if="carregando">Carregando rondas…</p>
    <template v-else>
      <div class="indicadores" v-if="painel">
        <article v-for="s in resumo" :class="s.tom">
          <div class="simbolo"><icone :nome="s.ico" :tamanho="21" /></div>
          <strong>{{ s.valor }}</strong
          ><span>{{ s.nome }}</span>
        </article>
      </div>
      <div class="pendencias" v-if="painel && pendentes.length">
        <h2>Rondas de dias anteriores sem encerramento ({{ pendentes.length }})</h2>
        <ul>
          <li v-for="p in pendentes" :key="p.id">
            <span>{{ dataBR(p.dataHora) }}, {{ hora(p.dataHora) }}: {{ p.vitima.nome }}</span>
            <button class="link" @click="detalhe = p">Abrir ronda</button>
          </li>
        </ul>
      </div>
      <div class="cartao">
        <header class="cartao-cab">
          <div>
            <small class="sobrelinha" v-if="painel">{{ dataBR(diaLocal()) }}</small>
            <h2>{{ painel ? "Agenda de hoje" : "Rondas cadastradas" }}</h2>
          </div>
          <a class="link" v-if="painel" href="#rondas"
            >Ver agenda completa <icone nome="seta" :tamanho="14"
          /></a>
        </header>
        <div class="filtros" v-if="!painel">
          <busca v-model="busca" placeholder="Buscar assistida, agente ou local" />
          <label class="compacto"
            >Situação<select v-model="filtro">
              <option value="">Todas</option>
              <option
                v-for="s in ['AGENDADA', 'EM_ANDAMENTO', 'CONCLUIDA', 'CANCELADA']"
                :value="s"
              >
                {{ rotulos[s] }}
              </option>
            </select></label
          >
          <label class="compacto">Data<input type="date" v-model="dia" /></label
          ><button
            class="link"
            v-if="busca || filtro || dia"
            @click="
              busca = '';
              filtro = '';
              dia = '';
            "
          >
            Limpar
          </button>
        </div>
        <div class="tabela agenda-tabela" v-if="visiveis.length">
          <table>
            <thead>
              <tr>
                <th>Horário</th>
                <th>Assistida / visita</th>
                <th>Responsável</th>
                <th>Situação</th>
                <th><span class="sr">Ações</span></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="r in visiveis" :key="r.id">
                <td>
                  <b class="hora">{{ hora(r.dataHora) }}</b
                  ><small v-if="!painel">{{ dataBR(r.dataHora) }}</small>
                </td>
                <td>
                  <b>{{ r.vitima.nome }}</b
                  ><small>{{ rotulos[r.tipo] }}</small>
                </td>
                <td>{{ r.agente.nome }}</td>
                <td><selo :valor="r.situacao" /></td>
                <td>
                  <div class="acoes-linha">
                    <button class="link" @click="detalhe = r" :aria-label="'Abrir ronda ' + r.id">
                      Abrir <icone nome="seta" :tamanho="13" />
                    </button>
                    <button
                      class="icone-btn"
                      v-if="!campo && !painel && r.situacao === 'AGENDADA'"
                      @click="abrirForm(r)"
                      :aria-label="'Editar ronda ' + r.id"
                    >
                      <icone nome="editar" :tamanho="16" />
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="vazio" v-else>
          <icone nome="rondas" :tamanho="26" />
          <h3>{{ painel ? "Nenhuma ronda para hoje" : "Nenhuma ronda encontrada" }}</h3>
          <p>
            {{
              painel
                ? "Consulte a agenda para ver outros dias."
                : "Verifique os filtros ou cadastre uma ronda."
            }}
          </p>
        </div>
      </div>
    </template>
    <modal
      v-if="form"
      :titulo="edicao ? 'Editar ronda' : 'Agendar ronda'"
      :ocupado="ocupado"
      @fechar="form = false"
      ><formulario
        :campos="camposRonda"
        :listas="listas"
        :registro="edicao"
        :ocupado="ocupado"
        :erro="erroForm"
        @cancelar="form = false"
        @salvar="salvar"
    /></modal>
    <detalhe-ronda
      v-if="detalhe"
      :ronda="detalhe"
      :campo="campo"
      @fechar="detalhe = null"
      @mudou="mudou"
    />
  </section>
  `,
};
