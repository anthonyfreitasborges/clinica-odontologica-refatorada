import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from './api.js';
import './consultations-page.css';

const months = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'];
const currency = value => value == null ? 'Não informado' : Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

function dateLabel(iso) {
  if (!iso) return 'Data não informada';
  const [year, month, day] = iso.split('-');
  return `${day} ${months[Number(month) - 1]} ${year}`;
}

function consultationStatus(value) {
  const states = {
    CANCELADO: ['Cancelada', 'cancelled'], REJEITADO: ['Recusada', 'cancelled'],
    REALIZADA: ['Realizada', 'completed'], APROVADO: ['Aprovada', 'approved'],
    PENDENTE: ['Pendente', 'pending'],
  };
  return states[value] || [value || 'Não informado', 'unknown'];
}

function paymentStatus(value) {
  const states = {
    SEM_COBRANCA: ['Sem cobrança', 'neutral'], PAGO: ['Pago', 'paid'], PENDENTE: ['Pendente', 'pending'],
  };
  return states[value] || ['Não informado', 'neutral'];
}

function StatusBadge({ value, payment = false }) {
  const [label, tone] = payment ? paymentStatus(value) : consultationStatus(value);
  return <span className={`history-badge history-badge--${tone}`}>{label}</span>;
}

function ConsultationDetails({ appointment, price, onClose, onCancel, cancelling }) {
  return <div className="history-overlay" onMouseDown={event => { if (event.target === event.currentTarget) onClose(); }}>
    <section role="dialog" aria-modal="true" aria-labelledby="history-details-title" className="history-dialog">
      <button type="button" className="history-dialog__close" onClick={onClose} aria-label="Fechar detalhes">×</button>
      <h2 id="history-details-title">Detalhes da consulta</h2>
      <dl>
        <div><dt>Atendimento</dt><dd>{appointment.servico}</dd></div>
        <div><dt>Profissional</dt><dd>{appointment.dentista}</dd></div>
        <div><dt>Data e horário</dt><dd>{dateLabel(appointment.dia)} às {appointment.horario}</dd></div>
        <div><dt>Valor</dt><dd>{currency(price)}</dd></div>
        <div><dt>Consulta</dt><dd><StatusBadge value={appointment.status}/></dd></div>
        <div><dt>Pagamento</dt><dd><StatusBadge value={appointment.pagamento} payment/></dd></div>
      </dl>
      {onCancel && <button type="button" className="history-dialog__cancel" disabled={cancelling} onClick={onCancel}>{cancelling ? 'Cancelando...' : 'Cancelar consulta'}</button>}
    </section>
  </div>;
}

export default function ConsultationsPage() {
  const [items, setItems] = useState([]);
  const [services, setServices] = useState([]);
  const [period, setPeriod] = useState('todos');
  const [status, setStatus] = useState('todas');
  const [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelling, setCancelling] = useState(false);

  useEffect(() => {
    let active = true;
    Promise.allSettled([api.agendamentos(), api.servicos()]).then(([appointments, serviceList]) => {
      if (!active) return;
      if (appointments.status === 'fulfilled') setItems(appointments.value);
      else setError('Não foi possível carregar as consultas.');
      if (serviceList.status === 'fulfilled') setServices(serviceList.value);
      setLoading(false);
    });
    return () => { active = false; };
  }, []);

  const today = new Date();
  const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  const filtered = useMemo(() => items.filter(item => {
    if (period === 'mes' && item.dia?.slice(0, 7) !== todayKey.slice(0, 7)) return false;
    if (period === 'ano' && item.dia?.slice(0, 4) !== todayKey.slice(0, 4)) return false;
    if (status !== 'todas' && consultationStatus(item.status)[1] !== status) return false;
    return true;
  }).sort((a, b) => `${b.dia} ${b.horario}`.localeCompare(`${a.dia} ${a.horario}`)), [items, period, status, todayKey]);

  const priceFor = item => item.valor;
  const canCancel = item => item.dia >= todayKey && ['PENDENTE', 'APROVADO'].includes(item.status);
  async function cancelSelected() {
    if (!selected || !canCancel(selected)) return;
    setCancelling(true);
    setError('');
    try {
      const updated = await api.cancelarAgendamento(selected.id);
      setItems(current => current.map(item => String(item.id) === String(selected.id) ? updated : item));
      setSelected(null);
    } catch { setError('Não foi possível cancelar a consulta.'); }
    finally { setCancelling(false); }
  }

  return <main className="history-page">
    <Link to="/paciente" className="history-back">← Voltar ao início</Link>
    <div className="consultations-heading"><div><h1>Consultas</h1><p className="history-intro">Acompanhe seus atendimentos e pagamentos.</p></div><Link className="consultations-new" to="/paciente/agendar">Agendar consulta</Link></div>

    <div className="history-filters">
      <label>Período<select value={period} onChange={event => setPeriod(event.target.value)}>
        <option value="todos">Todos os períodos</option><option value="mes">Este mês</option><option value="ano">Este ano</option>
      </select></label>
      <label>Situação da consulta<select value={status} onChange={event => setStatus(event.target.value)}>
        <option value="todas">Todas</option><option value="completed">Realizada</option><option value="cancelled">Cancelada ou recusada</option><option value="approved">Aprovada</option><option value="pending">Pendente</option>
      </select></label>
    </div>

    {error && <p role="alert" className="error">{error}</p>}
    {loading ? <p>Carregando consultas...</p> : filtered.length === 0 ? <p className="history-empty">Nenhuma consulta encontrada para os filtros selecionados.</p> : <>
      <div className="history-table-wrap"><table className="history-table"><thead><tr><th>Data e horário</th><th>Atendimento</th><th>Valor</th><th>Consulta</th><th>Pagamento</th><th><span className="sr-only">Detalhes</span></th></tr></thead>
        <tbody>{filtered.map(item => <tr key={item.id}>
          <td><strong>{dateLabel(item.dia)}</strong><span>{item.horario}</span></td>
          <td><strong>{item.servico}</strong><span>{item.dentista}</span></td>
          <td>{currency(priceFor(item))}</td>
          <td><StatusBadge value={item.status}/></td>
          <td><StatusBadge value={item.pagamento} payment/></td>
          <td><button type="button" className="history-open" onClick={() => setSelected(item)} aria-label={`Ver detalhes de ${item.servico} em ${dateLabel(item.dia)}`}>›</button></td>
        </tr>)}</tbody></table></div>

      <div className="history-mobile-list">{filtered.map(item => <article className="history-mobile-card" key={item.id}>
        <button type="button" className="history-mobile-card__open" onClick={() => setSelected(item)} aria-label={`Ver detalhes de ${item.servico} em ${dateLabel(item.dia)}`}>›</button>
        <p>{dateLabel(item.dia)} · {item.horario}</p><h2>{item.servico}</h2><span>{item.dentista}</span>
        <dl><div><dt>Valor</dt><dd>{currency(priceFor(item))}</dd></div><div><dt>Consulta</dt><dd><StatusBadge value={item.status}/></dd></div><div><dt>Pagamento</dt><dd><StatusBadge value={item.pagamento} payment/></dd></div></dl>
      </article>)}</div>
      <p className="history-count">{filtered.length} {filtered.length === 1 ? 'atendimento' : 'atendimentos'}</p>
    </>}
    <footer className="history-help">Precisa de ajuda? O contato da clínica será disponibilizado em breve.</footer>
    {selected && <ConsultationDetails appointment={selected} price={priceFor(selected)} onClose={() => setSelected(null)} onCancel={canCancel(selected) ? cancelSelected : null} cancelling={cancelling}/>}
  </main>;
}
