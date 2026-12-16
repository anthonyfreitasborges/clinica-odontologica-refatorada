import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api.js';
import { PageHeader, dateLabel } from '../secretary/SecretaryCommon.jsx';
import { ReviewForm, TreatmentForm, treatmentStatus } from './TreatmentForms.jsx';
import './clinical.css';

function RecordForm({ initial, consultations, allConsultations, busy, error, onCancel, onSave }) {
  const [form, setForm] = useState({ consultaId: initial?.consultaId || '', descricao: initial?.descricao || '', conduta: initial?.conduta || '' });
  function submit(event) { event.preventDefault(); onSave({ ...form, id: initial?.id }); }
  return <form className="secretary-panel clinical-form" onSubmit={submit}>
    <h2>{initial ? 'Editar registro clínico' : 'Novo registro clínico'}</h2>
    {initial ? <p>Consulta vinculada: {dateLabel(allConsultations.find(item => String(item.id) === String(initial.consultaId))?.dia)}</p> : <label className="secretary-field">Consulta realizada<select required value={form.consultaId} onChange={event => setForm(current => ({ ...current, consultaId: event.target.value }))}><option value="">Selecione uma consulta</option>{consultations.map(item => <option key={item.id} value={item.id}>{dateLabel(item.dia)} · {item.servico} · {item.dentista}</option>)}</select></label>}
    <label className="secretary-field">Avaliação e informações do atendimento<textarea required maxLength="4000" value={form.descricao} onChange={event => setForm(current => ({ ...current, descricao: event.target.value }))}/></label>
    <label className="secretary-field">Conduta e orientações<textarea maxLength="4000" value={form.conduta} onChange={event => setForm(current => ({ ...current, conduta: event.target.value }))}/></label>
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-form-actions"><button type="button" className="secretary-button--secondary" onClick={onCancel}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy || (!initial && !consultations.length)}>{busy ? 'Salvando...' : 'Salvar registro'}</button></div>
  </form>;
}

function ClinicalFields({ patient, busy, error, onCancel, onSave }) {
  const [fields, setFields] = useState({ alergias: patient.alergias || '', medicamentos: patient.medicamentos || '', obs_clinicas: patient.obs_clinicas || '' });
  return <form className="secretary-panel clinical-form" onSubmit={event => { event.preventDefault(); onSave(fields); }}><h2>Editar informações clínicas</h2>
    {[['alergias', 'Alergias', 500], ['medicamentos', 'Medicamentos em uso', 500], ['obs_clinicas', 'Observações clínicas', 1000]].map(([key, label, limit]) => <label className="secretary-field" key={key}>{label}<textarea maxLength={limit} value={fields[key]} onChange={event => setFields(current => ({ ...current, [key]: event.target.value }))}/></label>)}
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-form-actions"><button type="button" className="secretary-button--secondary" onClick={onCancel}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Salvando...' : 'Salvar informações'}</button></div>
  </form>;
}

export default function ClinicalChart({ role }) {
  const { cpf } = useParams();
  const [chart, setChart] = useState(null);
  const [mode, setMode] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const back = role === 'dentista' ? '/dentista/pacientes' : '/secretario/pacientes';

  async function reload() { setChart(await api.clinicaProntuario(cpf)); }
  useEffect(() => { let active = true; api.clinicaProntuario(cpf).then(data => { if (active) setChart(data); }).catch(() => { if (active) setError('Ficha não encontrada ou sem permissão de acesso.'); }); return () => { active = false; }; }, [cpf]);

  async function save(action, successMessage) {
    setBusy(true); setError(''); setSuccess('');
    try { await action(); await reload(); setMode(null); setSuccess(successMessage); }
    catch (cause) { setError(cause.message || 'Não foi possível salvar a ficha.'); }
    finally { setBusy(false); }
  }

  const patient = chart?.paciente;
  const formError = mode ? error : '';
  return <main className="secretary-page clinical-page">
    <Link className="secretary-link clinical-back" to={back}>← Voltar aos pacientes</Link>
    <PageHeader title={patient ? `Ficha de ${patient.nome}` : 'Ficha do paciente'} description="Prontuário e tratamentos compartilhados pela equipe autorizada."/>
    {success && <p role="status" className="secretary-success">{success}</p>}
    {error && !mode && <p role="alert" className="secretary-error">{error}</p>}
    {!chart ? !error && <p className="secretary-muted">Carregando ficha...</p> : <>
      <section className="secretary-panel clinical-summary"><div><strong>{patient.nome}</strong><span>CPF {patient.cpf} · {patient.email || 'Sem e-mail'}</span></div><span>{chart.consultas.length} {chart.consultas.length === 1 ? 'consulta realizada' : 'consultas realizadas'} · {chart.tratamentos.length} {chart.tratamentos.length === 1 ? 'tratamento' : 'tratamentos'}</span></section>
      <section className="clinical-section" aria-labelledby="clinical-info-title"><div className="clinical-section__heading"><h2 id="clinical-info-title">Informações clínicas</h2>{mode?.type !== 'clinical' && <button type="button" className="secretary-button--secondary" onClick={() => { setMode({ type: 'clinical' }); setError(''); }}>Editar</button>}</div>
        {mode?.type === 'clinical' ? <ClinicalFields patient={patient} busy={busy} error={formError} onCancel={() => { setMode(null); setError(''); }} onSave={data => save(() => api.clinicaAtualizarDados(cpf, data), 'Informações clínicas atualizadas.')}/> : <div className="secretary-panel clinical-info">{[['Alergias', patient.alergias], ['Medicamentos em uso', patient.medicamentos], ['Observações clínicas', patient.obs_clinicas]].map(([label, value]) => <div key={label}><strong>{label}</strong><p>{value || 'Não informado'}</p></div>)}</div>}</section>
      <section className="clinical-section" aria-labelledby="clinical-records-title"><div className="clinical-section__heading"><h2 id="clinical-records-title">Prontuário</h2>{mode?.type !== 'record' && <button type="button" className="secretary-button" disabled={!chart.consultasElegiveis.length} onClick={() => { setMode({ type: 'record' }); setError(''); }}>Adicionar registro</button>}</div>
        {mode?.type === 'record' && <RecordForm key={mode.item?.id || 'new'} initial={mode.item} consultations={chart.consultasElegiveis} allConsultations={chart.consultas} busy={busy} error={formError} onCancel={() => { setMode(null); setError(''); }} onSave={data => save(() => api.clinicaSalvarRegistro(cpf, data), 'Registro clínico salvo.')}/>}
        {chart.registros.length ? <div className="clinical-list">{chart.registros.map(entry => { const visit = chart.consultas.find(item => String(item.id) === String(entry.consultaId)); return <article className="secretary-panel" key={entry.id}><div className="clinical-card-heading"><div><h3>{visit ? `${dateLabel(visit.dia)} · ${visit.servico}` : 'Registro clínico'}</h3><small>Registrado por {entry.criadoPor}{entry.atualizadoPor !== entry.criadoPor ? ` · Editado por ${entry.atualizadoPor}` : ''}</small></div><button type="button" className="secretary-button--secondary" onClick={() => { setMode({ type: 'record', item: entry }); setError(''); }}>Editar</button></div><p>{entry.descricao}</p>{entry.conduta && <p><strong>Conduta:</strong> {entry.conduta}</p>}</article>; })}</div> : <p className="secretary-empty">Nenhum registro clínico cadastrado para este paciente.</p>}</section>
      <section className="clinical-section" aria-labelledby="clinical-treatments-title"><div className="clinical-section__heading"><h2 id="clinical-treatments-title">Tratamentos</h2>{mode?.type !== 'treatment' && <button type="button" className="secretary-button" disabled={!chart.consultasElegiveis.length} onClick={() => { setMode({ type: 'treatment' }); setError(''); }}>Novo tratamento</button>}</div>
        {mode?.type === 'treatment' && <TreatmentForm key={mode.item?.id || 'new'} initial={mode.item} consultations={chart.consultasElegiveis} busy={busy} error={formError} onCancel={() => { setMode(null); setError(''); }} onSave={data => save(() => mode.item ? api.clinicaAtualizarTratamento(mode.item.id, data) : api.clinicaCriarTratamento(data), 'Tratamento salvo.')}/>}
        {mode?.type === 'review' && <ReviewForm key={mode.item?.id || 'new'} treatment={mode.treatment} initial={mode.item} busy={busy} error={formError} onCancel={() => { setMode(null); setError(''); }} onSave={data => save(() => api.clinicaSalvarRevisao(mode.treatment.id, data), 'Revisão salva.')}/>}
        {chart.tratamentos.length ? <div className="clinical-list">{chart.tratamentos.map(item => <article className="secretary-panel clinical-treatment" key={item.id}><div className="clinical-card-heading"><div><h3>{item.nome}</h3><span>{item.paciente} · {item.dentista}</span></div><span className="secretary-badge secretary-badge--active">{treatmentStatus[item.status] || item.status}</span></div><p>{item.descricao}</p><p><strong>Próximo retorno:</strong> {item.proximoRetorno?.dia ? `${dateLabel(item.proximoRetorno.dia)}${item.proximoRetorno.horario ? ` às ${item.proximoRetorno.horario}` : ''}` : 'Não previsto'}</p><div className="clinical-card-actions"><button type="button" className="secretary-button--secondary" onClick={() => { setMode({ type: 'treatment', item }); setError(''); }}>Editar tratamento</button><button type="button" className="secretary-button" onClick={() => { setMode({ type: 'review', treatment: item }); setError(''); }}>Adicionar revisão</button></div>{item.revisoes?.length > 0 && <div className="clinical-reviews"><h4>Revisões</h4>{[...item.revisoes].sort((a, b) => b.dia.localeCompare(a.dia)).map(review => <div key={review.id}><div><strong>{dateLabel(review.dia)}</strong><button type="button" className="secretary-button--secondary" onClick={() => { setMode({ type: 'review', treatment: item, item: review }); setError(''); }}>Editar revisão</button></div><p>{review.descricao}</p>{review.observacoes && <p><strong>Observações:</strong> {review.observacoes}</p>}</div>)}</div>}</article>)}</div> : <p className="secretary-empty">Nenhum tratamento cadastrado para este paciente.</p>}</section>
    </>}
  </main>;
}
