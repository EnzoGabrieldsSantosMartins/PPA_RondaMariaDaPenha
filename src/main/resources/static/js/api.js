// O token CSRF acompanha as alterações. O navegador guarda a sessão em cookie HttpOnly.
let sessao;
export async function prepararSessao() {
  const r = await fetch('/sessao/inicio', { cache: 'no-store' });
  if (!r.ok) throw new Error('Não foi possível abrir a conexão com a central.');
  sessao = await r.json();
  return sessao;
}

export async function api(caminho, { method = 'GET', body } = {}) {
  const headers = { Accept: 'application/json' };
  let conteudo;
  if (method !== 'GET') {
    headers[sessao.cabecalho] = sessao.csrf;
    if (body instanceof URLSearchParams) conteudo = body;
    else if (body !== undefined) {
      headers['Content-Type'] = 'application/json';
      conteudo = JSON.stringify(body);
    }
  }
  const resposta = await fetch(caminho, { method, headers, body: conteudo, cache: 'no-store' });
  if (!resposta.ok) {
    if (resposta.status === 401 && !caminho.startsWith('/sessao/'))
      window.dispatchEvent(new Event('sessao-encerrada'));
    const json = await resposta.json().catch(() => ({}));
    const erro = new Error(json.erro || 'Falha na solicitação (HTTP ' + resposta.status + ').');
    erro.status = resposta.status;
    throw erro;
  }
  return resposta.status === 204 ? null : resposta.json();
}

export const rotulos = {
  AGENDADA: 'Agendada',
  EM_ANDAMENTO: 'Em andamento',
  CONCLUIDA: 'Concluída',
  CANCELADA: 'Cancelada',
  PATRULHA: 'Patrulha',
  VISITA_PREVENTIVA: 'Visita preventiva',
  ATIVA: 'Ativa',
  SUSPENSA: 'Suspensa',
  VENCIDA: 'Vencida',
  REVOGADA: 'Revogada',
  AMEACA: 'Ameaça',
  AGRESSAO: 'Agressão',
  APROXIMACAO_INDEVIDA: 'Aproximação indevida',
  DESCUMPRIMENTO_MEDIDA: 'Descumprimento de medida',
  OUTRO: 'Outro',
  ADMINISTRADOR: 'Administrador',
  COMANDO: 'Comando',
  AGENTE: 'Agente',
};
export const tiposOcorrencia = [
  'AMEACA',
  'AGRESSAO',
  'APROXIMACAO_INDEVIDA',
  'DESCUMPRIMENTO_MEDIDA',
  'OUTRO',
];
export function diaLocal(d = new Date()) {
  return [
    d.getFullYear(),
    String(d.getMonth() + 1).padStart(2, '0'),
    String(d.getDate()).padStart(2, '0'),
  ].join('-');
}
export const dataBR = (data) => (data ? data.slice(0, 10).split('-').reverse().join('/') : '—');
export const hora = (data) => data?.slice(11, 16) || '—';
export const momento = (data) => (data ? dataBR(data) + ' às ' + hora(data) : '—');
export const dataExtensa = () =>
  new Intl.DateTimeFormat('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' }).format(
    new Date(),
  );
export const normalizar = (valor) =>
  String(valor ?? '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase();
export const vigente = (m) =>
  m.status === 'ATIVA' &&
  (!m.dataInicio || m.dataInicio <= diaLocal()) &&
  (!m.dataFim || m.dataFim >= diaLocal());
