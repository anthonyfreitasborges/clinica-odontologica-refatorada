import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from './api.js';
import BookingCalendar from './BookingCalendar.jsx';
import './appointment-flow.css';

const steps = ['Serviço', 'Profissional', 'Data e horário', 'Confirmação'];
const money = value => Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
const displayDate = value => new Date(`${value}T12:00:00`).toLocaleDateString('pt-BR');

function Progress({ step }) {
  return <>
    <div className="booking-progress-mobile" aria-label={`Etapa ${step + 1} de 4: ${steps[step]}`}>
      <strong>Etapa {step + 1} de 4 · {steps[step]}</strong>
      <div className="booking-progress-bars" aria-hidden="true">{steps.map((label, index) => <span key={label} className={index <= step ? 'is-complete' : ''}/>)}</div>
      {step < 3 && <span>Próximo: {steps[step + 1].toLowerCase()}</span>}
    </div>
    <ol className="booking-progress-desktop" aria-label="Etapas do agendamento">
      {steps.map((label, index) => <li key={label} className={index === step ? 'is-current' : index < step ? 'is-complete' : ''}><span>{index + 1}</span>{label}</li>)}
    </ol>
  </>;
}

function SelectionCard({ title, description, detail, selected, onClick }) {
  return <button type="button" className={`booking-option${selected ? ' is-selected' : ''}`} aria-pressed={selected} onClick={onClick}>
    <span className="booking-option__mark" aria-hidden="true">{selected ? '✓' : ''}</span>
    <strong>{title}</strong>
    <span>{description}</span>
    {detail && <b>{detail}</b>}
  </button>;
}

function ScheduleSelection({ slots, selectedDate, selectedSlot, onDate, onSlot }) {
  const dates = [...new Set(slots.map(item => item.date))];
  const dailySlots = slots.filter(item => item.date === selectedDate);
  const morning = dailySlots.filter(item => Number(item.time.slice(0, 2)) < 12);
  const afternoon = dailySlots.filter(item => Number(item.time.slice(0, 2)) >= 12);
  const dateLabel = selectedDate && new Date(`${selectedDate}T12:00:00`).toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' });
  const longDate = dateLabel && dateLabel.charAt(0).toUpperCase() + dateLabel.slice(1);

  function TimeGroup({ title, items }) {
    if (items.length === 0) return null;
    return <div className="booking-time-group"><h4>{title}</h4><div className="booking-time-group__buttons">{items.map(item =>
      <button type="button" key={`${item.id}-${item.time}`} className={selectedSlot?.id === item.id && selectedSlot?.time === item.time ? 'is-selected' : ''}
        aria-pressed={selectedSlot?.id === item.id && selectedSlot?.time === item.time} onClick={() => onSlot(item)}>{item.time}{selectedSlot?.id === item.id && selectedSlot?.time === item.time ? ' ✓' : ''}</button>
    )}</div></div>;
  }

  return <div className="booking-schedule">
    <BookingCalendar availableDates={dates} selectedDate={selectedDate} onSelect={onDate}/>
    <div className="booking-schedule__times">
      {selectedDate ? <><h3>{longDate}</h3><p>{dailySlots.length} {dailySlots.length === 1 ? 'horário disponível' : 'horários disponíveis'}</p>
        <TimeGroup title="Manhã" items={morning}/><TimeGroup title="Tarde" items={afternoon}/>
        {selectedSlot && <div className="booking-selected-time">▣ <span>{displayDate(selectedSlot.date)} às {selectedSlot.time}</span></div>}
      </> : <p>Escolha um dia disponível no calendário.</p>}
    </div>
  </div>;
}

export default function AppointmentFlow({ embedded = false, onCancel, onComplete, initialServiceId = null }) {
  const navigate = useNavigate();
  const [step, setStep] = useState(0);
  const [services, setServices] = useState([]);
  const [dentists, setDentists] = useState([]);
  const [availability, setAvailability] = useState([]);
  const [service, setService] = useState(null);
  const [dentist, setDentist] = useState(null);
  const [slot, setSlot] = useState(null);
  const [selectedDate, setSelectedDate] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => { api.servicos().then(items => { setServices(items); setService(current => current || items.find(item => item.id === initialServiceId) || items[0] || null); }).catch(() => setError('Não foi possível carregar os serviços.')); }, [initialServiceId]);

  const now = new Date();
  const localNow = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}T${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
  const slots = useMemo(() => availability
    .flatMap(item => [...(item.manha || []), ...(item.tarde || [])].map(time => ({ id: item.id, date: item.data, time })))
    .filter(item => `${item.date}T${item.time}` >= localNow)
    .sort((a, b) => `${a.date} ${a.time}`.localeCompare(`${b.date} ${b.time}`)), [availability, localNow]);

  async function continueFlow() {
    setError('');
    if (step === 0 && service) {
      setBusy(true);
      try { setDentists(await api.dentistasPorServico(service.id)); setStep(1); }
      catch { setError('Não foi possível carregar os profissionais.'); }
      finally { setBusy(false); }
    } else if (step === 1 && dentist) {
      setBusy(true);
      try {
        const rows = await api.disponibilidades(dentist.id);
        setAvailability(rows);
        const dates = rows.filter(item => [...(item.manha || []), ...(item.tarde || [])].some(time => `${item.data}T${time}` >= localNow)).map(item => item.data).sort();
        setSelectedDate(dates[0] || null);
        setStep(2);
      }
      catch { setError('Não foi possível carregar os horários.'); }
      finally { setBusy(false); }
    } else if (step === 2 && slot) {
      setStep(3);
    } else if (step === 3) {
      setBusy(true);
      try {
        const association = dentist.dentistaServicoId ? dentist : await api.associacao(dentist.id, service.id);
        await api.criarAgendamento({ dentistaServicoId: association.dentistaServicoId, disponibilidadeId: slot.id, horario: slot.time, servicoId: service.id, dia: slot.date });
        onComplete?.();
        navigate('/paciente/agendamentos');
      } catch { setError('Não foi possível criar o agendamento. O horário pode ter sido ocupado.'); }
      finally { setBusy(false); }
    }
  }

  const selectedSummary = step === 0 ? service && `${service.nome} · ${money(service.preco)}` : step === 1 ? dentist?.nome : step === 2 ? slot && `${displayDate(slot.date)} às ${slot.time}` : service && `${service.nome} · ${money(service.preco)}`;
  const canContinue = Boolean(step === 0 ? service : step === 1 ? dentist : step === 2 ? slot : service && dentist && slot);

  return <main className={`booking-page${embedded ? ' booking-page--embedded' : ''}`}>
    {embedded ? <button type="button" className="booking-back" onClick={onCancel}>← Voltar à conversa</button>
      : <Link to="/paciente" className="booking-back">← Voltar ao início</Link>}
    <h1>Novo agendamento</h1>
    <Progress step={step}/>

    <section className="booking-stage" aria-live="polite">
      {step === 0 && <><h2>Qual serviço você deseja agendar?</h2><p>Selecione uma opção para continuar.</p><div className="booking-options">{services.map(item => <SelectionCard key={item.id} title={item.nome} description={item.descricao} detail={money(item.preco)} selected={service?.id === item.id} onClick={() => { setService(item); setDentist(null); setSlot(null); }}/>)}</div>{services.length === 0 && !error && <p>Carregando serviços...</p>}</>}
      {step === 1 && <><h2>Escolha um profissional</h2><p>Selecione quem realizará sua consulta.</p><div className="booking-options">{dentists.map(item => <SelectionCard key={item.id} title={item.nome} description={item.especialidade} selected={dentist?.id === item.id} onClick={() => { setDentist(item); setSlot(null); }}/>)}</div>{dentists.length === 0 && <p>Nenhum profissional disponível para este serviço.</p>}</>}
      {step === 2 && <><h2>Escolha a data e o horário</h2><p>Selecione um dia para ver os horários disponíveis.</p><ScheduleSelection slots={slots} selectedDate={selectedDate} selectedSlot={slot} onDate={date => { setSelectedDate(date); setSlot(null); }} onSlot={setSlot}/>{slots.length === 0 && <p>Nenhum horário disponível para este profissional.</p>}</>}
      {step === 3 && <><h2>Confirme seu agendamento</h2><p>Confira os dados antes de enviar a solicitação.</p><dl className="booking-review"><div><dt>Serviço</dt><dd>{service.nome}</dd></div><div><dt>Profissional</dt><dd>{dentist.nome}</dd></div><div><dt>Data e horário</dt><dd>{displayDate(slot.date)} às {slot.time}</dd></div><div><dt>Valor</dt><dd>{money(service.preco)}</dd></div></dl></>}
    </section>

    {error && <p className="error" role="alert">{error}</p>}
    <div className="booking-footer">
      <div className="booking-summary"><span>{selectedSummary ? (step === 0 ? 'Serviço selecionado' : 'Seleção atual') : 'Faça uma seleção para continuar'}</span>{selectedSummary && <strong>{selectedSummary}</strong>}</div>
      <div className="booking-footer__actions">{step > 0 && <button type="button" className="booking-previous" onClick={() => { setError(''); setStep(step - 1); }}>Voltar</button>}<button type="button" className="booking-continue" disabled={!canContinue || busy} onClick={continueFlow}>{busy ? 'Aguarde...' : step === 3 ? 'Confirmar agendamento' : 'Continuar →'}</button></div>
    </div>
    <p className="booking-help">Precisa de ajuda? O contato da clínica será disponibilizado em breve.</p>
  </main>;
}
