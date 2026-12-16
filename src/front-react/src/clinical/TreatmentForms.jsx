import { useState } from 'react';
import { dateLabel } from '../secretary/SecretaryCommon.jsx';

export const treatmentStatus = { INICIADO: 'Iniciado', EM_ANDAMENTO: 'Em andamento', CONCLUIDO: 'Concluído' };

export function TreatmentForm({ initial, consultations, busy, error, onCancel, onSave }) {
  const [form, setForm] = useState({
    consultaId: initial?.consultaId || '', nome: initial?.nome || '', descricao: initial?.descricao || '',
    status: initial?.status || 'INICIADO', dia: initial?.proximoRetorno?.dia || '', horario: initial?.proximoRetorno?.horario || '',
  });
  function update(key, value) { setForm(current => ({ ...current, [key]: value })); }
  function submit(event) {
    event.preventDefault();
    const appointment = consultations.find(item => String(item.id) === String(form.consultaId));
    if (!initial && !appointment) return;
    onSave({ consultaId: initial?.consultaId || appointment.id, pacienteCpf: initial?.pacienteCpf || appointment.pacienteCpf,
      nome: form.nome.trim(), descricao: form.descricao.trim(), status: form.status,
      proximoRetorno: form.status === 'CONCLUIDO' ? null : { dia: form.dia, horario: form.horario } });
  }
  return <form className="secretary-panel clinical-form" onSubmit={submit}>
    <h2>{initial ? 'Editar tratamento' : 'Novo tratamento'}</h2>
    {!initial && <label className="secretary-field">Consulta realizada<select required value={form.consultaId} onChange={event => update('consultaId', event.target.value)}><option value="">Selecione a consulta e o paciente</option>{consultations.map(item => <option key={item.id} value={item.id}>{item.paciente} · {dateLabel(item.dia)} · {item.servico}</option>)}</select></label>}
    <div className="secretary-form-grid"><label className="secretary-field">Nome do tratamento<input required maxLength="150" value={form.nome} onChange={event => update('nome', event.target.value)}/></label><label className="secretary-field">Situação<select value={form.status} onChange={event => update('status', event.target.value)}>{Object.entries(treatmentStatus).map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select></label><label className="secretary-field secretary-field--full">Descrição<textarea required maxLength="2000" value={form.descricao} onChange={event => update('descricao', event.target.value)}/></label></div>
    {form.status !== 'CONCLUIDO' && <div className="secretary-form-grid clinical-return"><label className="secretary-field">Próximo retorno<input required type="date" value={form.dia} onChange={event => update('dia', event.target.value)}/></label><label className="secretary-field">Horário previsto<input type="time" value={form.horario} onChange={event => update('horario', event.target.value)}/></label></div>}
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-form-actions"><button type="button" className="secretary-button--secondary" onClick={onCancel}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy || (!initial && !consultations.length)}>{busy ? 'Salvando...' : 'Salvar tratamento'}</button></div>
  </form>;
}

export function ReviewForm({ treatment, initial, busy, error, onCancel, onSave }) {
  const [form, setForm] = useState({ dia: initial?.dia || new Date().toISOString().slice(0, 10), descricao: initial?.descricao || '',
    observacoes: initial?.observacoes || '', status: treatment.status, retornoDia: treatment.proximoRetorno?.dia || '', retornoHorario: treatment.proximoRetorno?.horario || '' });
  function update(key, value) { setForm(current => ({ ...current, [key]: value })); }
  function submit(event) {
    event.preventDefault();
    onSave({ id: initial?.id, dia: form.dia, descricao: form.descricao.trim(), observacoes: form.observacoes.trim(), status: form.status,
      proximoRetorno: form.status === 'CONCLUIDO' ? null : { dia: form.retornoDia, horario: form.retornoHorario } });
  }
  return <form className="secretary-panel clinical-form" onSubmit={submit}>
    <h2>{initial ? 'Editar revisão' : 'Adicionar revisão'} · {treatment.nome}</h2>
    <div className="secretary-form-grid"><label className="secretary-field">Data da revisão<input required type="date" value={form.dia} onChange={event => update('dia', event.target.value)}/></label><label className="secretary-field">Situação após a revisão<select value={form.status} onChange={event => update('status', event.target.value)}>{Object.entries(treatmentStatus).map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select></label><label className="secretary-field secretary-field--full">Informações da revisão<textarea required maxLength="2000" value={form.descricao} onChange={event => update('descricao', event.target.value)}/></label><label className="secretary-field secretary-field--full">Observações<textarea maxLength="2000" value={form.observacoes} onChange={event => update('observacoes', event.target.value)}/></label></div>
    {form.status !== 'CONCLUIDO' && <div className="secretary-form-grid clinical-return"><label className="secretary-field">Próximo retorno<input required type="date" value={form.retornoDia} onChange={event => update('retornoDia', event.target.value)}/></label><label className="secretary-field">Horário previsto<input type="time" value={form.retornoHorario} onChange={event => update('retornoHorario', event.target.value)}/></label></div>}
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-form-actions"><button type="button" className="secretary-button--secondary" onClick={onCancel}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Salvando...' : 'Salvar revisão'}</button></div>
  </form>;
}
