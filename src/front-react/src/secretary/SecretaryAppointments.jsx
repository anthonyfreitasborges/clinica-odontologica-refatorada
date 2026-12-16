import { useEffect, useMemo, useState } from 'react';
import { api } from '../api.js';
import { PageHeader, dateLabel } from './SecretaryCommon.jsx';

const statusNames = { PENDENTE: 'Pendente', APROVADO: 'Aprovada', REALIZADA: 'Realizada', CANCELADO: 'Cancelada', REJEITADO: 'Recusada' };
const paymentNames = { PENDENTE: 'Pendente', PAGO: 'Pago', SEM_COBRANCA: 'Sem cobrança' };

export default function SecretaryAppointments() {
  const [items, setItems] = useState([]);
  const [status, setStatus] = useState('todos');
  const [period, setPeriod] = useState('todos');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  const [editingPayment, setEditingPayment] = useState(null);
  const [paymentForm, setPaymentForm] = useState({ pagamento: 'PENDENTE', valor: '' });
  const [paymentError, setPaymentError] = useState('');

  function editPayment(item) {
    setEditingPayment(item.id);
    setPaymentForm({ pagamento: item.pagamento || 'PENDENTE', valor: String(item.valor ?? '') });
    setPaymentError('');
  }

  async function savePayment(event, id) {
    event.preventDefault();
    const valor = Number(paymentForm.valor);
    if (!Number.isFinite(valor) || valor < 0 || paymentForm.valor === '') {
      setPaymentError('Informe um valor válido.'); return;
    }
    try {
      const updated = await api.secretariaAtualizarPagamento(id, { ...paymentForm, valor });
      setItems(current => current.map(item => item.id === id ? updated : item));
      setEditingPayment(null); setPaymentError('');
    } catch { setPaymentError('Não foi possível salvar o pagamento.'); }
  }

  function paymentCell(item) {
    if (editingPayment === item.id) return <form onSubmit={event => savePayment(event, item.id)}>
      <select aria-label="Situação do pagamento" value={paymentForm.pagamento} onChange={event => setPaymentForm(current => ({ ...current, pagamento: event.target.value, valor: event.target.value === 'SEM_COBRANCA' ? '0' : current.valor }))}>
        {Object.entries(paymentNames).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
      </select>
      <input aria-label="Valor cobrado" type="number" min="0" step="0.01" value={paymentForm.valor} onChange={event => setPaymentForm(current => ({ ...current, valor: event.target.value }))}/>
      <button type="submit">Salvar</button><button type="button" onClick={() => setEditingPayment(null)}>Cancelar</button>
      {paymentError && <small role="alert">{paymentError}</small>}
    </form>;
    return <><span>{paymentNames[item.pagamento] || 'Não informado'} · {item.valor == null ? 'Valor não informado' : Number(item.valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })}</span>
      <button type="button" onClick={() => editPayment(item)}>Editar pagamento</button></>;
  }

  useEffect(() => {
    let active = true;
    api.secretariaAgendamentos().then(data => { if (active) setItems(data); })
      .catch(() => { if (active) setError(true); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const today = new Date();
  const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  const visible = useMemo(() => items.filter(item => {
    if (status !== 'todos' && item.status !== status) return false;
    if (period === 'futuras' && item.dia < todayKey) return false;
    if (period === 'anteriores' && item.dia >= todayKey) return false;
    return true;
  }).sort((a, b) => `${b.dia} ${b.horario}`.localeCompare(`${a.dia} ${a.horario}`)), [items, status, period, todayKey]);

  return <main className="secretary-page">
    <PageHeader title="Consultas" description="Consulte os agendamentos da clínica."/>
    <div className="secretary-form-grid secretary-filters">
      <label className="secretary-field">Período<select value={period} onChange={event => setPeriod(event.target.value)}><option value="todos">Todos</option><option value="futuras">Hoje e futuras</option><option value="anteriores">Anteriores</option></select></label>
      <label className="secretary-field">Situação<select value={status} onChange={event => setStatus(event.target.value)}><option value="todos">Todas</option>{Object.entries(statusNames).map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select></label>
    </div>
    {error && <p role="alert" className="secretary-error">Não foi possível carregar as consultas.</p>}
    {loading ? <p className="secretary-muted">Carregando consultas...</p> : visible.length ? <>
      <div className="secretary-table-wrap secretary-desktop-table"><table className="secretary-table"><thead><tr><th>Data e hora</th><th>Paciente</th><th>Serviço</th><th>Profissional</th><th>Situação</th><th>Pagamento</th></tr></thead><tbody>{visible.map(item => <tr key={item.id}><td>{dateLabel(item.dia)}<br/><small>{item.horario}</small></td><td>{item.paciente || 'Não informado'}</td><td>{item.servico}</td><td>{item.dentista}</td><td><span className={`secretary-badge${item.status === 'PENDENTE' ? ' secretary-badge--pending' : item.status === 'CANCELADO' || item.status === 'REJEITADO' ? ' secretary-badge--cancelled' : ' secretary-badge--active'}`}>{statusNames[item.status] || item.status}</span></td><td>{paymentCell(item)}</td></tr>)}</tbody></table></div>
      <div className="secretary-mobile-list">{visible.map(item => <article className="secretary-panel" key={item.id}><strong>{item.paciente || 'Paciente'} · {item.servico}</strong><span>{dateLabel(item.dia)} às {item.horario}</span><span>{item.dentista}</span><span className="secretary-badge">{statusNames[item.status] || item.status}</span>{paymentCell(item)}</article>)}</div>
      <p className="secretary-muted">{visible.length} {visible.length === 1 ? 'consulta' : 'consultas'}</p>
    </> : !error && <p className="secretary-empty">Nenhuma consulta encontrada para esses filtros.</p>}
  </main>;
}
