import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { PageHeader, dateLabel } from '../secretary/SecretaryCommon.jsx';
import { ReviewForm, TreatmentForm, treatmentStatus } from '../clinical/TreatmentForms.jsx';
import '../clinical/clinical.css';

export default function DentistTreatments() {
  const [items, setItems] = useState([]);
  const [consultations, setConsultations] = useState([]);
  const [mode, setMode] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState('TODOS');

  async function reload() { const [treatments, visits] = await Promise.all([api.clinicaTratamentos(), api.dentistaAgendamentos()]); setItems(treatments); setConsultations(visits.filter(item => item.status === 'REALIZADA')); }
  useEffect(() => { let active = true; Promise.all([api.clinicaTratamentos(), api.dentistaAgendamentos()]).then(([treatments, visits]) => { if (active) { setItems(treatments); setConsultations(visits.filter(item => item.status === 'REALIZADA')); } }).catch(() => { if (active) setError('Não foi possível carregar os tratamentos.'); }).finally(() => { if (active) setLoading(false); }); return () => { active = false; }; }, []);
  const visible = useMemo(() => items.filter(item => (status === 'TODOS' || item.status === status)
    && `${item.paciente} ${item.nome}`.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().includes(query.trim().normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase())), [items, status, query]);

  async function save(action, message) {
    setBusy(true); setError(''); setSuccess('');
    try { await action(); await reload(); setMode(null); setSuccess(message); }
    catch (cause) { setError(cause.message || 'Não foi possível salvar.'); }
    finally { setBusy(false); }
  }
  return <main className="secretary-page dentist-page">
    <PageHeader title="Tratamentos" description="Acompanhe tratamentos e registre cada revisão." action={<button type="button" className="secretary-button" disabled={!consultations.length} onClick={() => { setMode({ type: 'create' }); setError(''); }}>Novo tratamento</button>}/>
    {success && <p role="status" className="secretary-success">{success}</p>}
    {error && !mode && <p role="alert" className="secretary-error">{error}</p>}
    {!consultations.length && !loading && <p className="secretary-notice">Para iniciar um tratamento, marque uma consulta confirmada como realizada em Consultas.</p>}
    {mode?.type === 'create' && <TreatmentForm consultations={consultations} busy={busy} error={error} onCancel={() => { setMode(null); setError(''); }} onSave={data => save(() => api.clinicaCriarTratamento(data), 'Tratamento cadastrado.')}/>}
    {mode?.type === 'review' && <ReviewForm treatment={mode.item} busy={busy} error={error} onCancel={() => { setMode(null); setError(''); }} onSave={data => save(() => api.clinicaSalvarRevisao(mode.item.id, data), 'Revisão salva.')}/>}
    <div className="secretary-form-grid clinical-treatment-filters"><label className="secretary-field">Buscar paciente ou tratamento<input type="search" value={query} onChange={event => setQuery(event.target.value)}/></label><label className="secretary-field">Situação<select value={status} onChange={event => setStatus(event.target.value)}><option value="TODOS">Todas</option>{Object.entries(treatmentStatus).map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select></label></div>
    {loading ? <p className="secretary-muted">Carregando tratamentos...</p> : visible.length ? <div className="clinical-treatment-grid">{visible.map(item => <article className="secretary-panel" key={item.id}><div className="clinical-card-heading"><div><h2>{item.nome}</h2><span>{item.paciente}</span></div><span className="secretary-badge secretary-badge--active">{treatmentStatus[item.status]}</span></div><p>{item.descricao}</p><p><strong>Próximo retorno:</strong> {item.proximoRetorno?.dia ? dateLabel(item.proximoRetorno.dia) : 'Não previsto'}</p><div className="clinical-card-actions"><Link className="secretary-button--secondary" to={`/dentista/pacientes/${encodeURIComponent(item.pacienteCpf)}`}>Abrir ficha</Link><button type="button" className="secretary-button" onClick={() => { setMode({ type: 'review', item }); setError(''); }}>Adicionar revisão</button></div></article>)}</div> : <p className="secretary-empty">{query || status !== 'TODOS' ? 'Nenhum tratamento encontrado para este filtro.' : 'Nenhum tratamento cadastrado.'}</p>}
  </main>;
}
