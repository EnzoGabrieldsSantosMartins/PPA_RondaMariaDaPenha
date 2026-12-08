import * as L from '../vendor/leaflet/leaflet.esm.js';
import { api, momento } from './api.js';

const nomes = { RONDA: 'Ronda', OCORRENCIA: 'Ocorrência' };
const chave = p => p.tipo + '-' + p.id;
const titulo = p => nomes[p.tipo] + ' #' + p.id;

function texto(conteudo) {
  const span = document.createElement('span');
  span.textContent = conteudo;
  return span;
}

export default {
  props: ['perfil'],
  data() {
    return { pontos: [], filtro: '', dia: '', ruas: false, carregando: true, erro: '', avisoBase: '', avisoRuas: '' };
  },
  computed: {
    visiveis() {
      return this.pontos.filter(p => (!this.filtro || p.tipo === this.filtro) &&
        (!this.dia || p.dataHora.startsWith(this.dia)));
    },
  },
  created() {
    // Objetos Leaflet mantêm referências entre si e ficam fora do estado reativo do Vue.
    this.geo = { marcadores: new Map(), rotulos: [], ativo: true };
  },
  mounted() {
    const g = this.geo;
    g.mapa = L.map(this.$refs.tela, { minZoom: 2, maxZoom: 19, zoomAnimation: false, fadeAnimation: false }).setView([-12.5, -41.6], 6);
    g.mapa.createPane('limites');
    g.mapa.getPane('limites').style.zIndex = 250;
    g.mapa.createPane('rotulosLocais');
    g.mapa.getPane('rotulosLocais').style.zIndex = 375;
    g.mapa.getPane('rotulosLocais').style.pointerEvents = 'none';
    g.base = L.layerGroup().addTo(g.mapa);
    g.nomes = L.layerGroup().addTo(g.mapa);
    g.pontos = L.layerGroup().addTo(g.mapa);
    g.mapa.attributionControl.addAttribution('Limites territoriais: IBGE');
    L.control.scale({ imperial: false }).addTo(g.mapa);
    g.mapa.on('moveend zoomend', this.desenharNomes);
    g.tamanho = new ResizeObserver(() => g.mapa.invalidateSize());
    g.tamanho.observe(this.$refs.tela);
    this.carregarBase();
    this.carregarPontos();
  },
  beforeUnmount() {
    const g = this.geo;
    g.ativo = false;
    g.tamanho.disconnect();
    g.mapa.off('moveend zoomend', this.desenharNomes);
    g.mapa.remove();
  },
  watch: {
    visiveis() { this.desenharPontos(); },
    ruas(ativa) {
      const g = this.geo;
      this.avisoRuas = '';
      if (ativa) {
        if (!g.ruas) {
          g.ruas = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19, referrerPolicy: 'strict-origin-when-cross-origin',
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>',
          });
          g.ruas.on('tileerror', () => {
            if (g.ativo && this.ruas) this.avisoRuas = 'Algumas ruas não carregaram. Desmarque a camada para voltar à base local.';
          });
        }
        g.base.remove();
        g.nomes.remove();
        g.ruas.addTo(g.mapa);
        g.mapa.attributionControl.removeAttribution('Limites territoriais: IBGE');
      } else {
        g.ruas?.remove();
        g.base.addTo(g.mapa);
        g.nomes.addTo(g.mapa);
        g.mapa.attributionControl.addAttribution('Limites territoriais: IBGE');
        this.desenharNomes();
      }
    },
  },
  methods: {
    titulo, chave, momento,
    async carregarBase() {
      try {
        const [ufs, municipios] = await Promise.all([
          api('/vendor/mapas/estados.json'), api('/vendor/mapas/bahia.json'),
        ]);
        const g = this.geo;
        if (!g.ativo) return;
        for (const [dados, municipal] of [[ufs, false], [municipios, true]]) {
          L.geoJSON(dados, {
            pane: 'limites', interactive: false,
            style: { color: municipal ? '#b3bfaf' : '#97a99c', weight: municipal ? 0.8 : 1.4,
              fillColor: municipal ? '#edf1e8' : '#e9eee7', fillOpacity: 1 },
            onEachFeature(feature, camada) {
              g.rotulos.push({ nome: feature.properties.nome, centro: camada.getBounds().getCenter(), municipal });
            },
          }).addTo(g.base);
        }
        this.desenharNomes();
      } catch {
        if (this.geo.ativo) this.avisoBase = 'Não foi possível abrir os limites territoriais locais.';
      }
    },
    desenharNomes() {
      const g = this.geo;
      if (!g.ativo || this.ruas) return;
      g.nomes.clearLayers();
      const zoom = g.mapa.getZoom();
      if (zoom < 4) return;
      const visao = g.mapa.getBounds();
      const usados = [];
      for (const r of g.rotulos) {
        if (r.municipal !== (zoom >= 8) || !visao.contains(r.centro)) continue;
        const pos = g.mapa.latLngToContainerPoint(r.centro);
        if (usados.some(p => Math.abs(p.x-pos.x) < 95 && Math.abs(p.y-pos.y) < 24)) continue;
        usados.push(pos);
        L.tooltip({ permanent: true, direction: 'center', pane: 'rotulosLocais', className: 'nome-territorio' })
          .setLatLng(r.centro).setContent(texto(r.nome)).addTo(g.nomes);
      }
    },
    async carregarPontos() {
      this.erro = '';
      this.carregando = true;
      try {
        const pontos = await api(this.perfil === 'AGENTE' ? '/campo/mapa/pontos' : '/mapa/pontos');
        if (this.geo.ativo) this.pontos = pontos;
      } catch (e) {
        if (this.geo.ativo) this.erro = e.message;
      } finally {
        if (this.geo.ativo) this.carregando = false;
      }
    },
    desenharPontos() {
      const g = this.geo;
      g.pontos.clearLayers();
      g.marcadores.clear();
      for (const p of this.visiveis) {
        const ronda = p.tipo === 'RONDA';
        const pos = [p.latitude, p.longitude];
        const marcador = L.marker(pos, {
          title: titulo(p), alt: titulo(p),
          icon: L.divIcon({ className: 'pino ' + (ronda ? 'pino-ronda' : 'pino-ocorrencia'),
            html: ronda ? 'R' : 'O', iconSize: [28, 28], iconAnchor: [14, 14] }),
        });
        const info = document.createElement('div');
        info.append(texto(titulo(p)), document.createElement('br'), texto(momento(p.dataHora)));
        if (!ronda) info.append(document.createElement('br'), texto('Ronda #' + p.rondaId));
        info.append(document.createElement('br'), texto(pos.join(', ')));
        marcador.bindPopup(info).addTo(g.pontos);
        g.marcadores.set(chave(p), marcador);
      }
      this.enquadrar();
    },
    enquadrar() {
      if (!this.visiveis.length) return;
      this.geo.mapa.fitBounds(this.visiveis.map(p => [p.latitude,p.longitude]), { padding: [32,32], maxZoom: 14, animate: false });
    },
    focalizar(p) {
      this.geo.mapa.setView([p.latitude,p.longitude], Math.max(this.geo.mapa.getZoom(), 13), { animate: false });
      this.geo.marcadores.get(chave(p))?.openPopup();
    },
  },
  template: `
    <section>
      <div class="cab-pagina"><h1>Mapa de rondas</h1><button class="sec" @click="carregarPontos" :disabled="carregando">Atualizar pontos</button></div>
      <div class="cartao filtros">
        <label>Tipo de registro<select v-model="filtro"><option value="">Todos</option><option value="RONDA">Rondas</option><option value="OCORRENCIA">Ocorrências</option></select></label>
        <label>Data do registro<input type="date" v-model="dia" /></label>
        <button class="link" v-if="dia || filtro" @click="dia=''; filtro=''">Limpar filtros</button>
        <button class="sec" @click="enquadrar" :disabled="!visiveis.length">Enquadrar pontos</button>
      </div>
      <p v-if="erro || avisoBase || avisoRuas" class="alerta" role="alert">{{ erro || avisoBase || avisoRuas }}</p>
      <div class="cartao mapa-cartao">
        <div ref="tela" class="mapa-tela" aria-label="Mapa interativo de rondas e ocorrências"></div>
        <div class="mapa-rodape"><span><b class="amostra ronda">R</b> Ronda</span><span><b class="amostra ocorrencia">O</b> Ocorrência</span>
          <label class="opcao-ruas"><input type="checkbox" v-model="ruas" aria-describedby="ruas-info"/> Mostrar ruas online</label></div>
        <p id="ruas-info" class="mapa-nota">A base local inclui os estados do Brasil e os municípios da Bahia. Ativar as ruas solicita ao OpenStreetMap imagens da área exibida.</p>
      </div>
      <div class="cartao"><header class="cartao-cab"><h2>Registros com coordenadas</h2><span role="status">{{ carregando ? 'Carregando…' : visiveis.length + ' ponto(s)' }}</span></header>
        <p v-if="!carregando && !visiveis.length" class="vazio">Nenhum ponto para os filtros selecionados. Registre as coordenadas no atendimento ou no agendamento.</p>
        <ul v-else class="lista-mapa"><li v-for="p in visiveis" :key="chave(p)"><div><b>{{ titulo(p) }}</b><small>{{ momento(p.dataHora) }} · {{ p.latitude }}, {{ p.longitude }}</small></div>
          <button class="link" :aria-label="'Localizar ' + titulo(p)" @click="focalizar(p)">Ver no mapa</button></li></ul>
      </div>
    </section>`,
};
