import { rotulos } from './api.js';

const caminhos = {
  alvo: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18 M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8',
  painel: 'M3 3h7v8H3z M14 3h7v5h-7z M14 12h7v9h-7z M3 15h7v6H3z',
  rondas: 'M3 6h18v15H3z M7 3v6 M17 3v6 M3 11h18 M7 15h3 M14 15h3',
  pessoas:
    'M15 21v-2a5 5 0 0 0-10 0v2 M10 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M17 5a4 4 0 0 1 0 7 M18 15a5 5 0 0 1 3 5',
  medidas: 'M12 3 3 7v5c0 5 5 8 9 10 4-2 9-5 9-10V7z M8 12l3 3 5-6',
  ocorrencias: 'M5 3h10l4 4v14H5z M14 3v5h5 M8 12h8 M8 16h6',
  relatorios: 'M3 3v18h18 M7 16v-4 M12 16V7 M17 16v-7',
  usuarios: 'M7 10V7a5 5 0 0 1 10 0v3 M4 10h16v11H4z M12 14v3',
  sair: 'M10 4H4v16h6 M9 12h12 M16 7l5 5-5 5',
  seta: 'm9 5 7 7-7 7',
  mais: 'M12 5v14 M5 12h14',
  relogio: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18 M12 7v5l4 2',
  busca: 'M10 3a7 7 0 1 0 0 14 7 7 0 0 0 0-14 M15 15l6 6',
  fechar: 'M5 5l14 14 M19 5 5 19',
  menu: 'M3 6h18 M3 12h18 M3 18h18',
  check: 'm4 12 5 5L20 6',
  local: 'M12 21s7-7 7-12a7 7 0 0 0-14 0c0 5 7 12 7 12z M12 7a2 2 0 1 0 0 4 2 2 0 0 0 0-4',
  chave: 'M8 13a5 5 0 1 1 3-4l9 0v4h-3v3h-3v-4h-3',
  editar: 'm4 16 11-11 4 4L8 20l-5 1z',
};
export const Icone = {
  props: ['nome', 'tamanho'],
  computed: {
    d() {
      return caminhos[this.nome];
    },
  },
  template:
    '<svg aria-hidden="true" :width="tamanho || 18" :height="tamanho || 18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round"><path :d="d"/></svg>',
};
export const Selo = {
  props: ['valor'],
  data: () => ({ rotulos }),
  template:
    '<span class="selo" :class="(valor || \'\').toLowerCase()">{{rotulos[valor] || valor}}</span>',
};
export const Modal = {
  props: ['titulo', 'ocupado'],
  emits: ['fechar'],
  mounted() {
    this.anterior = document.activeElement;
    this.$refs.caixa.showModal();
  },
  beforeUnmount() {
    this.$refs.caixa.close();
    this.anterior?.focus();
  },
  template: `
  <dialog
    ref="caixa"
    class="modal"
    @cancel.prevent="!ocupado && $emit('fechar')"
    aria-labelledby="titulo-modal"
  >
    <header>
      <h2 id="titulo-modal">{{ titulo }}</h2>
      <button
        type="button"
        class="icone-btn"
        aria-label="Fechar"
        :disabled="ocupado"
        @click="$emit('fechar')"
      >
        <icone nome="fechar" />
      </button>
    </header>
    <div class="modal-corpo"><slot /></div>
  </dialog>
  `,
};
export const Busca = {
  props: ['modelValue', 'placeholder'],
  emits: ['update:modelValue'],
  template: `
  <label class="busca"
    ><icone nome="busca" /><input
      type="search"
      :aria-label="placeholder"
      :placeholder="placeholder"
      :value="modelValue"
      @input="$emit('update:modelValue', $event.target.value)"
  /></label>
  `,
};
