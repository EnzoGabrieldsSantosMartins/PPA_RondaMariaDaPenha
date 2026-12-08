// Os nomes dos campos correspondem aos atributos das entidades Java.
export const secoes = {
  vitimas: {
    titulo: 'Assistidas',
    singular: 'assistida',
    caminho: '/vitimas',
    campos: [
      { id: 'nome', nome: 'Nome', obrig: true, max: 100 },
      { id: 'cpf', nome: 'CPF', obrig: true, max: 14 },
      { id: 'endereco', nome: 'Endereço', max: 200 },
      { id: 'telefone', nome: 'Telefone', max: 15 },
      { id: 'contatoEmergencia', nome: 'Contato de emergência', max: 100 },
      { id: 'latitude', nome: 'Latitude', tipo: 'number', min: -90, max: 90 },
      { id: 'longitude', nome: 'Longitude', tipo: 'number', min: -180, max: 180 },
    ],
  },
  agressores: {
    titulo: 'Agressores',
    singular: 'agressor',
    caminho: '/agressores',
    campos: [
      { id: 'nome', nome: 'Nome', obrig: true, max: 100 },
      { id: 'cpf', nome: 'CPF', obrig: true, max: 14 },
      { id: 'endereco', nome: 'Endereço', max: 200 },
      { id: 'telefone', nome: 'Telefone', max: 15 },
      { id: 'historicoJudicial', nome: 'Histórico judicial', tipo: 'textarea' },
    ],
  },
  agentes: {
    titulo: 'Agentes',
    singular: 'agente',
    caminho: '/agentes',
    campos: [
      { id: 'nome', nome: 'Nome', obrig: true, max: 100 },
      { id: 'matricula', nome: 'Matrícula', obrig: true, max: 20 },
      { id: 'posto', nome: 'Posto ou graduação', max: 50 },
      { id: 'contato', nome: 'Contato', max: 15 },
    ],
  },
  medidas: {
    titulo: 'Medidas protetivas',
    singular: 'medida',
    caminho: '/medidas-protetivas',
    campos: [
      { id: 'vitima', nome: 'Assistida', lista: 'vitimas', obrig: true, fixo: true },
      { id: 'agressor', nome: 'Agressor', lista: 'agressores', obrig: true, fixo: true },
      { id: 'tipo', nome: 'Tipo de medida', obrig: true, max: 100 },
      { id: 'dataInicio', nome: 'Início', tipo: 'date', obrig: true },
      { id: 'dataFim', nome: 'Término', tipo: 'date' },
      {
        id: 'status',
        nome: 'Situação',
        opcoes: ['ATIVA', 'SUSPENSA', 'REVOGADA', 'VENCIDA'],
        obrig: true,
      },
    ],
  },
  usuarios: {
    titulo: 'Contas de acesso',
    singular: 'conta',
    caminho: '/usuarios',
    campos: [
      { id: 'login', nome: 'Login', obrig: true, max: 50 },
      { id: 'senha', nome: 'Senha', tipo: 'password', obrig: true, minlength: 6 },
      { id: 'perfil', nome: 'Perfil', obrig: true, opcoes: ['AGENTE', 'COMANDO', 'ADMINISTRADOR'] },
      { id: 'agenteId', nome: 'Agente vinculado', lista: 'agentes' },
    ],
  },
};
export const camposRonda = [
  { id: 'vitima', nome: 'Assistida', lista: 'vitimas', obrig: true, fixo: true },
  { id: 'agente', nome: 'Agente responsável', lista: 'agentes', obrig: true, fixo: true },
  { id: 'dataHora', nome: 'Data e horário', tipo: 'datetime-local', obrig: true },
  { id: 'tipo', nome: 'Tipo de ronda', opcoes: ['VISITA_PREVENTIVA', 'PATRULHA'], obrig: true },
  { id: 'local', nome: 'Local da visita', max: 200 },
  { id: 'observacoes', nome: 'Observações', tipo: 'textarea' },
  { id: 'latitude', nome: 'Latitude', tipo: 'number', min: -90, max: 90 },
  { id: 'longitude', nome: 'Longitude', tipo: 'number', min: -180, max: 180 },
];
