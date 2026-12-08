// Cada clique pede uma única leitura. A gravação é feita pelo formulário que usa o componente.
export default {
  props: ['latitude', 'longitude', 'obrigatorio'],
  emits: ['update:latitude', 'update:longitude', 'buscando'],
  data() {
    return { buscando: false, mensagem: '', ativo: true };
  },
  beforeUnmount() {
    this.ativo = false;
    if (this.buscando) this.$emit('buscando', false);
  },
  methods: {
    preencher(campo, valor) {
      this.mensagem = '';
      this.$emit('update:' + campo, valor === '' ? null : Number(valor));
    },
    localizar() {
      if (!window.isSecureContext || !navigator.geolocation) {
        this.mensagem = 'A localização precisa de HTTPS ou localhost e de um navegador compatível. Você pode informar as coordenadas abaixo.';
        return;
      }
      this.buscando = true;
      this.$emit('buscando', true);
      const finalizar = () => {
        this.buscando = false;
        this.$emit('buscando', false);
      };
      navigator.geolocation.getCurrentPosition(
        ({ coords }) => {
          if (!this.ativo) return;
          this.$emit('update:latitude', Number(coords.latitude.toFixed(6)));
          this.$emit('update:longitude', Number(coords.longitude.toFixed(6)));
          this.mensagem = 'Localização preenchida. Precisão estimada de ' + Math.ceil(coords.accuracy) + ' m.';
          finalizar();
        },
        (erro) => {
          if (!this.ativo) return;
          const motivos = { 1: 'Permissão de localização negada.', 2: 'Localização indisponível.', 3: 'O dispositivo demorou para responder.' };
          this.mensagem = (motivos[erro.code] || 'Falha ao obter a localização.') + ' Você pode preencher os campos manualmente.';
          finalizar();
        },
        { enableHighAccuracy: true, maximumAge: 0, timeout: 15000 },
      );
    },
  },
  template: `
    <fieldset class="coordenadas">
      <legend>Coordenadas do registro</legend>
      <button type="button" class="sec" :disabled="buscando" @click="localizar">
        <icone nome="local" />{{ buscando ? 'Obtendo localização…' : 'Usar minha localização' }}
      </button>
      <p class="muted" role="status">{{ mensagem || 'Use a posição deste dispositivo quando estiver no local do registro.' }}</p>
      <div class="campos">
        <label>Latitude<input type="number" step="any" min="-90" max="90" :value="latitude"
          :required="obrigatorio || (longitude !== null && longitude !== '' && longitude !== undefined)"
          @input="preencher('latitude', $event.target.value)" /></label>
        <label>Longitude<input type="number" step="any" min="-180" max="180" :value="longitude"
          :required="obrigatorio || (latitude !== null && latitude !== '' && latitude !== undefined)"
          @input="preencher('longitude', $event.target.value)" /></label>
      </div>
    </fieldset>`,
};
