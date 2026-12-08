import Coordenadas from './coordenadas.js';
import { rotulos } from './api.js';

export default {
  components: { Coordenadas },
  props: ['campos', 'registro', 'listas', 'erro', 'ocupado', 'acao'],
  emits: ['salvar', 'cancelar'],
  data() {
    const valores = {};
    for (const c of this.campos) {
      const v = this.registro?.[c.id];
      valores[c.id] = c.lista && v && typeof v === 'object' ? v.id : (v ?? (c.opcoes?.[0] || ''));
    }
    return { valores, rotulos, buscando: false };
  },
  computed: {
    temCoordenadas() { return this.campos.some(c => c.id === 'latitude'); },
    camposComuns() { return this.campos.filter(c => !['latitude', 'longitude'].includes(c.id)); },
  },
  methods: {
    salvar() {
      if (this.buscando || this.ocupado) return;
      const dados = {};
      for (const c of this.campos) {
        let valor = this.valores[c.id];
        if (typeof valor === 'string' && c.tipo !== 'password') valor = valor.trim();
        if (valor === '') valor = null;
        if (valor !== null && c.lista)
          valor = c.id.endsWith('Id') ? Number(valor) : { id: Number(valor) };
        if (valor !== null && c.tipo === 'number') valor = Number(valor);
        dados[c.id] = valor;
      }
      this.$emit('salvar', dados);
    },
  },
  template: `
  <form @submit.prevent="salvar">
    <div class="campos">
      <label
        v-for="c in camposComuns"
        :key="c.id"
        :class="{ largo: c.tipo === 'textarea' || c.id === 'endereco' || c.id === 'local' }"
      >
        <span
          >{{ c.nome
          }}<span
            v-if="c.obrig || (c.id === 'agenteId' && valores.perfil === 'AGENTE')"
            class="asterisco"
          >
            *</span
          ></span
        >
        <select
          v-if="c.lista"
          v-model="valores[c.id]"
          :required="c.obrig || (c.id === 'agenteId' && valores.perfil === 'AGENTE')"
          :disabled="!!registro?.id && c.fixo"
        >
          <option value="">Selecione</option>
          <option v-for="item in listas?.[c.lista]" :key="item.id" :value="item.id">
            {{ item.nome }}
          </option>
        </select>
        <select v-else-if="c.opcoes" v-model="valores[c.id]" :required="c.obrig">
          <option v-for="v in c.opcoes" :value="v">{{ rotulos[v] }}</option>
        </select>
        <textarea
          v-else-if="c.tipo === 'textarea'"
          v-model="valores[c.id]"
          rows="3"
          :required="c.obrig"
        ></textarea>
        <input
          v-else
          v-model="valores[c.id]"
          :type="c.tipo || 'text'"
          :required="c.obrig"
          :maxlength="c.tipo !== 'number' ? c.max : undefined"
          :minlength="c.minlength"
          :step="c.tipo === 'number' ? 'any' : undefined"
          :min="c.min ?? (c.id === 'dataFim' ? valores.dataInicio : undefined)"
          :max="c.tipo === 'number' ? c.max : undefined"
          :autocomplete="c.tipo === 'password' ? 'new-password' : 'off'"
        />
        <small v-if="c.lista && !listas?.[c.lista]?.length"
          >Cadastre uma opção na seção Cadastros.</small
        ></label
      >
    </div>
    <coordenadas v-if="temCoordenadas" v-model:latitude="valores.latitude"
      v-model:longitude="valores.longitude" @buscando="buscando = $event" />
    <p class="alerta" role="alert" v-if="erro">{{ erro }}</p>
    <footer class="acoes">
      <button type="button" class="sec" :disabled="ocupado" @click="$emit('cancelar')">
        Cancelar</button
      ><button class="prim" :disabled="ocupado || buscando">
        {{ ocupado ? "Salvando…" : acao || "Salvar" }}
      </button>
    </footer>
  </form>
  `,
};
