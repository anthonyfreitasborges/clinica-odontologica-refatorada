import { useEffect, useMemo, useState } from 'react';
import { api } from '../api.js';
import { ConfirmDialog, PageHeader, dateLabel } from '../secretary/SecretaryCommon.jsx';
import { Link } from 'react-router-dom';

const labels = { PENDENTE: 'Pendente', APROVADO: 'Confirmada', REJEITADO: 'Recusada', CANCELADO: 'Cancelada', REALIZADA: 'Realizada' };
const normalizeName = value => String(value || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('pt-BR');
const todayIso = () => { const now = new Date(); return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`; };

export default function DentistAppointments() {
  const [items, setItems] = useState([]);
  const [filter, setFilter] = useState('PENDENTE');
  const [nameQuery, setNameQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [rejecting, setRejecting] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    api.dentistaAgendamentos().then(result => { if (active) setItems(result); })
      .catch(() => { if (active) setError('Não foi possível carregar as consultas.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const pendingCount = items.filter(item => item.status === 'PENDENTE').length;
  const approvedCount = items.filter(item => item.status === 'APROVADO').length;
  const visible = useMemo(() => {
    const query = normalizeName(nameQuery.trim());
    return items.filter(item => (filter === 'TODAS' || item.status === filter)
      && (!query || normalizeName(item.paciente).includes(query)))
      .sort((a, b) => `${a.dia} ${a.horario}`.localeCompare(`${b.dia} ${b.horario}`));
  }, [items, filter, nameQuery]);

  async function update(id, action) {
    setBusyId(id); setError(''); setSuccess('');
    try {
      const updated = action === 'aprovar' ? await api.dentistaAprovar(id) : action === 'realizar' ? await api.dentistaRealizar(id) : await api.dentistaRecusar(id);
      setItems(current => current.map(item => String(item.id) === String(id) ? updated : item));
      setSuccess(action === 'aprovar' ? 'Consulta confirmada.' : action === 'realizar' ? 'Atendimento concluído. O paciente já aparece em Meus pacientes.' : 'Consulta recusada.');
      setRejecting(null);
    } catch { setError('Não foi possível atualizar a consulta. Recarregue a página e confira o status.'); setRejecting(null); }
    finally { setBusyId(null); }
  }

  return <main className="secretary-page dentist-page">
    <PageHeader title="Consultas recebidas" description="Responda às solicitações vinculadas à sua agenda."/>
    {success && <p role="status" className="secretary-success">{success}</p>}
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="dentist-tabs" role="tablist" aria-label="Situação das consultas">
      {[['PENDENTE', `Pendentes (${pendingCount})`], ['APROVADO', `Confirmadas (${approvedCount})`], ['TODAS', `Todas (${items.length})`]].map(([value, label]) => <button key={value} type="button" role="tab" aria-selected={filter === value} onClick={() => setFilter(value)}>{label}</button>)}
    </div>
    <div className="dentist-name-search"><label htmlFor="dentist-patient-search">Buscar paciente por nome</label><div><svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" aria-hidden="true"><circle cx="10.8" cy="10.8" r="6.7"/><path d="m16 16 5 5"/></svg><input id="dentist-patient-search" type="search" placeholder="Digite o nome do paciente" value={nameQuery} onChange={event => setNameQuery(event.target.value)}/>{nameQuery && <button type="button" onClick={() => setNameQuery('')}>Limpar</button>}</div></div>
    {loading ? <p className="secretary-muted">Carregando consultas...</p> : visible.length ? <div className="dentist-appointment-list">{visible.map(item => <article className="secretary-panel dentist-appointment" key={item.id}><div className="dentist-appointment__main"><div><h2>{item.paciente || 'Paciente'}</h2><p>{item.servico}</p></div><span className={`secretary-badge${item.status === 'PENDENTE' ? ' secretary-badge--pending' : item.status === 'APROVADO' || item.status === 'REALIZADA' ? ' secretary-badge--active' : ' secretary-badge--cancelled'}`}>{labels[item.status] || item.status}</span></div><div className="dentist-appointment__details"><span><small>Data</small>{dateLabel(item.dia)}</span><span><small>Horário</small>{item.horario}</span></div>{item.status === 'PENDENTE' && <div className="dentist-appointment__actions"><button type="button" className="secretary-button" disabled={busyId === item.id} onClick={() => update(item.id, 'aprovar')}>Confirmar consulta</button><button type="button" className="secretary-button--secondary" disabled={busyId === item.id} onClick={() => setRejecting(item)}>Recusar</button></div>}{item.status === 'APROVADO' && item.dia <= todayIso() && <div className="dentist-appointment__actions"><button type="button" className="secretary-button" disabled={busyId === item.id} onClick={() => update(item.id, 'realizar')}>Marcar realizada</button></div>}{item.status === 'REALIZADA' && item.pacienteCpf && <div className="dentist-appointment__actions"><Link className="secretary-button" to={`/dentista/pacientes/${encodeURIComponent(item.pacienteCpf)}`}>Abrir prontuário</Link></div>}</article>)}</div> : <p className="secretary-empty">{nameQuery.trim() ? 'Nenhuma consulta encontrada para este paciente.' : filter === 'PENDENTE' ? 'Nenhuma solicitação pendente.' : 'Nenhuma consulta nesta situação.'}</p>}
    {rejecting && <ConfirmDialog title="Recusar consulta?" message={`A solicitação de ${rejecting.paciente} em ${dateLabel(rejecting.dia)} será recusada.`} busy={busyId === rejecting.id} onCancel={() => setRejecting(null)} onConfirm={() => update(rejecting.id, 'recusar')}/>}
  </main>;
}
