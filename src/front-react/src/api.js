const base = import.meta.env.VITE_API_URL || '/api';

const defaultMessages = {
  400: 'Dados inválidos. Confira os campos e tente novamente.',
  401: 'Sessão expirada. Faça login novamente.',
  403: 'Você não tem permissão para esta ação.',
  404: 'Registro não encontrado.',
  409: 'A operação conflita com dados já cadastrados.',
  429: 'Muitas tentativas. Aguarde um pouco e tente novamente.',
  503: 'Serviço temporariamente indisponível.',
};

// O backend responde erros como {"mensagem": "..."}; se vier outro formato, usa uma mensagem padrão.
async function errorMessage(response) {
  const text = await response.text().catch(() => '');
  if (text) {
    try {
      const data = JSON.parse(text);
      if (data?.mensagem) return data.mensagem;
    } catch {
      if (!text.trimStart().startsWith('<')) return text;
    }
  }
  return defaultMessages[response.status] || `Erro HTTP ${response.status}`;
}

export async function request(path, { timeoutMs = 15000, ...options } = {}) {
  const auth = JSON.parse(sessionStorage.getItem('auth_user') || 'null');
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const response = await fetch(`${base}${path}`, {
      ...options,
      signal: controller.signal,
      headers: {
        ...(options.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }),
        ...(auth?.token ? { Authorization: `Bearer ${auth.token}` } : {}),
        ...options.headers,
      },
    });
    if (!response.ok) {
      if (response.status === 401 && auth?.token) {
        sessionStorage.removeItem('auth_user');
        window.dispatchEvent(new Event('auth-expired'));
      }
      const error = new Error(await errorMessage(response));
      error.status = response.status;
      throw error;
    }
    return response.status === 204 ? null : response.json();
  } finally {
    clearTimeout(timeout);
  }
}

export const api = {
  assistenteEnviar: (data) => request('/assistente/mensagem', { method: 'POST', body: JSON.stringify(data), timeoutMs: 60000 }),
  assistenteEnviarImagem: (data) => request('/assistente/imagem', { method: 'POST', body: data, timeoutMs: 60000 }),
  login: (data) => request('/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  me: () => request('/auth/me'),
  cadastrarConta: (data) => request('/auth/cadastro', { method: 'POST', body: JSON.stringify(data) }),
  paciente: () => request('/paciente/me'),
  tratamentos: () => request('/tratamentos/paciente'),
  servicos: () => request('/servicos'),
  dentistasPorServico: (id) => request(`/dentista-servico/servico/${id}`),
  disponibilidades: (id) => request(`/disponibilidades${id ? `?dentistaId=${encodeURIComponent(id)}` : ''}`),
  associacao: (dentistaId, servicoId) => request(`/dentista-servico/buscar?dentistaId=${encodeURIComponent(dentistaId)}&servicoId=${encodeURIComponent(servicoId)}`),
  agendamentos: () => request('/agendamentos/paciente'),
  criarAgendamento: (data) => request('/agendamentos', { method: 'POST', body: JSON.stringify(data) }),
  cancelarAgendamento: (id) => request(`/agendamentos/${id}/cancelar`, { method: 'PATCH' }),
  secretariaBuscarPacientes: async ({ nome = '', cpf = '' }) => {
    const digits = cpf.replace(/\D/g, '');
    if (digits) {
      try { return [await request(`/pacientes/${encodeURIComponent(digits)}`)]; }
      catch (error) { if (error.status === 404) return []; throw error; }
    }
    return request(`/pacientes?nome=${encodeURIComponent(nome.trim())}`);
  },
  secretariaCriarPaciente: (data) => request('/pacientes', { method: 'POST', body: JSON.stringify(data) }),
  secretariaAtualizarPaciente: (cpf, data) => request(`/pacientes/${encodeURIComponent(cpf)}`, { method: 'PUT', body: JSON.stringify(data) }),
  secretariaInativarPaciente: (cpf) => request(`/pacientes/${encodeURIComponent(cpf)}/inativar`, { method: 'PATCH' }),
  secretariaExcluirPaciente: (cpf) => request(`/pacientes/${encodeURIComponent(cpf)}`, { method: 'DELETE' }),
  secretariaCriarServico: (data) => request('/servicos', { method: 'POST', body: JSON.stringify(data) }),
  secretariaAtualizarServico: (id, data) => request(`/servicos/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  secretariaExcluirServico: (id) => request(`/servicos/${id}`, { method: 'DELETE' }),
  secretariaDentistas: () => request('/dentistas'),
  secretariaCriarDentista: data => request('/dentistas', { method: 'POST', body: JSON.stringify(data) }),
  secretariaAgendamentos: () => request('/agendamentos'),
  secretariaRiscoClinico: () => request('/indicadores/risco-clinico'),
  secretariaEquipamentos: () => request('/equipamentos'),
  secretariaSalvarEquipamento: item => request(`/equipamentos${item.id ? `/${encodeURIComponent(item.id)}` : ''}`,
    { method: item.id ? 'PUT' : 'POST', body: JSON.stringify(item) }),
  secretariaExcluirEquipamento: id => request(`/equipamentos/${encodeURIComponent(id)}`, { method: 'DELETE' }),
  secretariaAtualizarPagamento: (id, data) => request(`/agendamentos/${encodeURIComponent(id)}/pagamento`,
    { method: 'PATCH', body: JSON.stringify(data) }),
  dentistaAgendamentos: () => request('/agendamentos/dentista'),
  dentistaAprovar: id => request(`/agendamentos/${encodeURIComponent(id)}/aprovar`, { method: 'PATCH' }),
  dentistaRecusar: id => request(`/agendamentos/${encodeURIComponent(id)}/recusar`, { method: 'PATCH' }),
  dentistaRealizar: id => request(`/agendamentos/${encodeURIComponent(id)}/realizar`, { method: 'PATCH' }),
  dentistaPacientes: () => request('/clinica/pacientes/dentista'),
  clinicaProntuario: cpf => request(`/clinica/pacientes/${encodeURIComponent(cpf)}/prontuario`),
  clinicaAtualizarDados: (cpf, data) => request(`/clinica/pacientes/${encodeURIComponent(cpf)}/dados-clinicos`, { method: 'PUT', body: JSON.stringify(data) }),
  clinicaSalvarRegistro: (cpf, data) => request(`/clinica/pacientes/${encodeURIComponent(cpf)}/registros${data.id ? `/${encodeURIComponent(data.id)}` : ''}`, { method: data.id ? 'PUT' : 'POST', body: JSON.stringify(data) }),
  clinicaTratamentos: () => request('/clinica/tratamentos'),
  clinicaCriarTratamento: data => request('/clinica/tratamentos', { method: 'POST', body: JSON.stringify(data) }),
  clinicaAtualizarTratamento: (id, data) => request(`/clinica/tratamentos/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(data) }),
  clinicaSalvarRevisao: (id, data) => request(`/clinica/tratamentos/${encodeURIComponent(id)}/revisoes${data.id ? `/${encodeURIComponent(data.id)}` : ''}`, { method: data.id ? 'PUT' : 'POST', body: JSON.stringify(data) }),
  dentistaDisponibilidades: () => request('/disponibilidades'),
  dentistaCriarDisponibilidade: data => request('/disponibilidades', { method: 'POST', body: JSON.stringify(data) }),
  dentistaAtualizarDisponibilidade: (id, data) => request(`/disponibilidades/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(data) }),
  dentistaExcluirDisponibilidade: id => request(`/disponibilidades/${encodeURIComponent(id)}`, { method: 'DELETE' }),
};
