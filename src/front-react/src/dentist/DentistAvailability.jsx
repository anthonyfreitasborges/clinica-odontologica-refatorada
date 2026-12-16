import { useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api.js';
import { ConfirmDialog, PageHeader, dateLabel } from '../secretary/SecretaryCommon.jsx';

const todayIso = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
};

const minutesFromTime = time => {
  const [hours, minutes] = time.split(':').map(Number);
  return hours * 60 + minutes;
};

const timeFromMinutes = minutes => `${String(Math.floor(minutes / 60)).padStart(2, '0')}:${String(minutes % 60).padStart(2, '0')}`;

function generateTimes(start, end, step) {
  if (!start || !end) throw new Error('Informe o início e o fim do intervalo.');
  const first = minutesFromTime(start);
  const last = minutesFromTime(end);
  if (first >= last) throw new Error('O fim do intervalo deve ser posterior ao início.');
  const times = [];
  for (let minute = first; minute < last; minute += Number(step)) times.push(timeFromMinutes(minute));
  if (times.length > 48) throw new Error('Escolha um intervalo menor ou aumente o tempo entre horários.');
  return times;
}

const weekdayLabel = iso => new Intl.DateTimeFormat('pt-BR', { weekday: 'long' }).format(new Date(`${iso}T12:00:00`));
const longDateLabel = iso => new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' }).format(new Date(`${iso}T12:00:00`));

function periodLabel(items, start, end) {
  const first = start || items[0]?.data;
  const last = end || items.at(-1)?.data;
  if (!first) return 'Horários cadastrados';
  if (!last || first === last) return longDateLabel(first);
  const firstDate = new Date(`${first}T12:00:00`);
  const lastDate = new Date(`${last}T12:00:00`);
  if (firstDate.getMonth() === lastDate.getMonth() && firstDate.getFullYear() === lastDate.getFullYear()) {
    return `${firstDate.getDate()} a ${longDateLabel(last)}`;
  }
  return `${longDateLabel(first)} a ${longDateLabel(last)}`;
}

function Icon({ name }) {
  const shapes = {
    plus: <path d="M12 4v16M4 12h16"/>,
    search: <><circle cx="10.8" cy="10.8" r="6.7"/><path d="m16 16 5 5"/></>,
    lock: <><rect x="5" y="10" width="14" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></>,
    edit: <><path d="m4 16 11-11 4 4L8 20l-5 1zM13 7l4 4"/></>,
    trash: <><path d="M4 7h16M9 7V4h6v3M6 7l1 14h10l1-14M10 11v6M14 11v6"/></>,
    info: <><circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7h.01"/></>,
  };
  return <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{shapes[name]}</svg>;
}

function DayCard({ item, hasAppointments, onEdit, onDelete }) {
  const count = item.manha.length + item.tarde.length;
  return <article className="secretary-panel dentist-day">
    <div className="dentist-day__header"><div><h3>{dateLabel(item.data)}</h3><p>{weekdayLabel(item.data)}</p></div><span>{count} {count === 1 ? 'horário' : 'horários'}</span></div>
    <div className="dentist-day__times">
      {[['Manhã', item.manha], ['Tarde', item.tarde]].map(([label, times]) => <div key={label}><strong>{label}</strong><div>{times.length ? times.map(time => <span className="dentist-time" key={time}>{time}</span>) : <small>Sem horários</small>}</div></div>)}
    </div>
    <div className="dentist-day__footer">
      {hasAppointments && <div className="dentist-day__locked"><Icon name="lock"/><span><strong>Há consultas vinculadas a este dia.</strong><small>Edição e exclusão indisponíveis.</small></span></div>}
      <div className="dentist-day__actions"><button type="button" className="secretary-button--secondary" disabled={hasAppointments} onClick={onEdit}><Icon name="edit"/>Editar</button><button type="button" className="dentist-delete" disabled={hasAppointments} onClick={onDelete}><Icon name="trash"/>Excluir</button></div>
    </div>
  </article>;
}

function AvailabilityDialog({ initial, busy, saveError, onClose, onSave }) {
  const dialogRef = useRef(null);
  const [date, setDate] = useState(initial?.data || '');
  const [morning, setMorning] = useState(initial?.manha || []);
  const [afternoon, setAfternoon] = useState(initial?.tarde || []);
  const [start, setStart] = useState('');
  const [end, setEnd] = useState('');
  const [step, setStep] = useState('60');
  const [error, setError] = useState('');

  useEffect(() => {
    const oldOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const onKeyDown = event => {
      if (event.key === 'Escape' && !busy) onClose();
      if (event.key !== 'Tab') return;
      const elements = [...dialogRef.current.querySelectorAll('button:not(:disabled), input:not(:disabled), select:not(:disabled)')];
      if (event.shiftKey && document.activeElement === elements[0]) { event.preventDefault(); elements.at(-1)?.focus(); }
      else if (!event.shiftKey && document.activeElement === elements.at(-1)) { event.preventDefault(); elements[0]?.focus(); }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => { document.body.style.overflow = oldOverflow; document.removeEventListener('keydown', onKeyDown); };
  }, [busy, onClose]);

  function addInterval() {
    try {
      const times = generateTimes(start, end, step);
      const newMorning = times.filter(time => time < '12:00');
      const newAfternoon = times.filter(time => time >= '12:00');
      if (times.every(time => morning.includes(time) || afternoon.includes(time))) throw new Error('Esses horários já foram adicionados.');
      setMorning(current => [...new Set([...current, ...newMorning])].sort());
      setAfternoon(current => [...new Set([...current, ...newAfternoon])].sort());
      setError('');
    } catch (cause) { setError(cause.message); }
  }

  function submit(event) {
    event.preventDefault();
    if (!morning.length && !afternoon.length) { setError('Adicione ao menos um horário antes de salvar.'); return; }
    setError(''); onSave({ data: date, manha: morning, tarde: afternoon });
  }

  return <div className="secretary-overlay" onMouseDown={event => { if (event.target === event.currentTarget && !busy) onClose(); }}><section ref={dialogRef} className="dentist-dialog" role="dialog" aria-modal="true" aria-labelledby="dentist-dialog-title"><header><div><h2 id="dentist-dialog-title">{initial ? 'Editar horários' : 'Adicionar horários'}</h2><p>Informe a data e os horários disponíveis para pacientes.</p></div><button type="button" aria-label="Fechar" onClick={onClose} disabled={busy}>×</button></header><form onSubmit={submit}>
    <label className="secretary-field">Data de atendimento<input autoFocus required type="date" min={initial ? undefined : todayIso()} value={date} onChange={event => setDate(event.target.value)}/></label>
    <div className="dentist-interval"><h3>Adicionar vários horários</h3><p>Defina um período e o intervalo entre os atendimentos.</p><div className="dentist-interval__fields">
      <label className="secretary-field">Início<input type="time" value={start} onChange={event => setStart(event.target.value)}/></label>
      <label className="secretary-field">Fim<input type="time" value={end} onChange={event => setEnd(event.target.value)}/></label>
      <label className="secretary-field">A cada<select value={step} onChange={event => setStep(event.target.value)}><option value="15">15 minutos</option><option value="30">30 minutos</option><option value="45">45 minutos</option><option value="60">1 hora</option></select></label>
      <button type="button" className="secretary-button--secondary" onClick={addInterval} disabled={busy}><Icon name="plus"/>Adicionar</button>
    </div><small>O horário final é o limite e não entra na lista. Você pode adicionar mais de um período.</small></div>
    <div className="dentist-selected-times"><h3>Horários selecionados <span>({morning.length + afternoon.length})</span></h3>
      {[['Manhã', morning, setMorning], ['Tarde', afternoon, setAfternoon]].map(([label, times, update]) => <div className="dentist-selected-times__row" key={label}><strong>{label}</strong><div>{times.length ? times.map(time => <button type="button" key={time} aria-label={`Remover ${time}`} title={`Remover ${time}`} disabled={busy} onClick={() => update(current => current.filter(item => item !== time))}>{time}<span aria-hidden="true">×</span></button>) : <small>Nenhum horário</small>}</div></div>)}
    </div>
    {(error || saveError) && <p role="alert" className="secretary-error">{error || saveError}</p>}
    <div className="dentist-dialog__actions"><button type="button" className="secretary-button--secondary" onClick={onClose} disabled={busy}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Salvando...' : 'Salvar horários'}</button></div>
  </form></section></div>;
}

export default function DentistAvailability() {
  const [items, setItems] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [period, setPeriod] = useState({ start: '', end: '' });
  const [filterError, setFilterError] = useState('');
  const [editing, setEditing] = useState(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [deleting, setDeleting] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    Promise.all([api.dentistaDisponibilidades(), api.dentistaAgendamentos()])
      .then(([days, visits]) => { if (active) { setItems(days); setAppointments(visits); } })
      .catch(() => { if (active) setError('Não foi possível carregar os horários.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const today = todayIso();
  const visible = useMemo(() => items.filter(item => item.data >= today
    && (!period.start || item.data >= period.start)
    && (!period.end || item.data <= period.end))
    .sort((a, b) => a.data.localeCompare(b.data)), [items, period, today]);
  const slotCount = visible.reduce((total, item) => total + item.manha.length + item.tarde.length, 0);

  function applyFilter(event) {
    event.preventDefault();
    if (startDate && endDate && startDate > endDate) {
      setFilterError('A data final deve ser igual ou posterior à data inicial.');
      return;
    }
    setFilterError('');
    setPeriod({ start: startDate, end: endDate });
  }

  function clearFilter() {
    setStartDate(''); setEndDate(''); setFilterError('');
    setPeriod({ start: '', end: '' });
  }

  async function save(data) {
    if (items.some(item => item.data === data.data && item.id !== editing?.id)) {
      setError('Já existe um cadastro para esta data. Edite os horários desse dia.'); return;
    }
    setBusy(true); setError(''); setSuccess('');
    try {
      const result = editing ? await api.dentistaAtualizarDisponibilidade(editing.id, data) : await api.dentistaCriarDisponibilidade(data);
      setItems(current => [...current.filter(item => item.id !== result.id), result]);
      setDialogOpen(false); setEditing(null); setSuccess(editing ? 'Horários atualizados.' : 'Horários cadastrados.');
    } catch { setError('Não foi possível salvar. Confira os dados e tente novamente.'); }
    finally { setBusy(false); }
  }

  async function remove() {
    setBusy(true); setError(''); setSuccess('');
    try {
      await api.dentistaExcluirDisponibilidade(deleting.id);
      setItems(current => current.filter(item => item.id !== deleting.id));
      setSuccess('Horários excluídos.');
    } catch { setError('Não foi possível excluir. Pode haver consultas vinculadas a esta data.'); }
    finally { setBusy(false); setDeleting(null); }
  }

  const linked = item => appointments.some(visit => visit.disponibilidadeId === item.id);

  return <main className="secretary-page dentist-page">
    <PageHeader title="Meus horários" description="Configure sua disponibilidade e consulte os horários por período." action={<button type="button" className="secretary-button" onClick={() => { setEditing(null); setDialogOpen(true); setError(''); setSuccess(''); }}><Icon name="plus"/>Adicionar horários</button>}/>
    {success && <p role="status" className="secretary-success">{success}</p>}
    {error && !dialogOpen && <p role="alert" className="secretary-error">{error}</p>}
    <form className="secretary-panel dentist-period" onSubmit={applyFilter}>
      <h2>Filtrar por período</h2>
      <div className="dentist-period__fields"><label className="secretary-field">Data inicial<input type="date" value={startDate} onChange={event => setStartDate(event.target.value)}/></label><label className="secretary-field">Data final<input type="date" value={endDate} onChange={event => setEndDate(event.target.value)}/></label><button type="submit" className="secretary-button"><Icon name="search"/>Filtrar</button><button type="button" className="dentist-period__clear" onClick={clearFilter}>Limpar</button></div>
      {filterError && <p role="alert" className="secretary-error">{filterError}</p>}
    </form>
    <section className="dentist-availability-results" aria-labelledby="dentist-period-title">
      <div className="dentist-availability-results__heading"><h2 id="dentist-period-title">{periodLabel(visible, period.start, period.end)}</h2><p>{visible.length} {visible.length === 1 ? 'dia' : 'dias'} · {slotCount} {slotCount === 1 ? 'horário cadastrado' : 'horários cadastrados'}</p></div>
      {loading ? <p className="secretary-muted">Carregando horários...</p> : visible.length ? <div className="dentist-availability-list">{visible.map(item => <DayCard key={item.id} item={item} hasAppointments={linked(item)} onEdit={() => { setEditing(item); setDialogOpen(true); setError(''); }} onDelete={() => setDeleting(item)}/>)}</div> : <p className="secretary-empty">Nenhum horário futuro encontrado para este período.</p>}
    </section>
    {dialogOpen && <AvailabilityDialog initial={editing} busy={busy} saveError={error} onClose={() => { setDialogOpen(false); setEditing(null); setError(''); }} onSave={save}/>}
    {deleting && <ConfirmDialog title="Excluir horários?" message={`Todos os horários de ${dateLabel(deleting.data)} serão removidos. Esta ação não pode ser desfeita.`} busy={busy} onCancel={() => setDeleting(null)} onConfirm={remove}/>}
  </main>;
}
