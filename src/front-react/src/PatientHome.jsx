import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from './api.js';
import AssistantDialog from './AssistantDialog.jsx';
import './patient-home.css';

export function Icon({ name, size = 28 }) {
  const paths = {
    calendar: <><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4M17 3v4M3 10h18"/></>,
    calendarPlus: <><rect x="3" y="5" width="16" height="15" rx="2"/><path d="M7 3v4M15 3v4M3 10h16M20 17v6M17 20h6"/></>,
    home: <><path d="m3 11 9-8 9 8v9a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1z"/></>,
    clock: <><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></>,
    arrow: <><path d="M3 12h18m-7-7 7 7-7 7"/></>,
    sparkle: <><path d="m12 2 2.4 7.6L22 12l-7.6 2.4L12 22l-2.4-7.6L2 12l7.6-2.4z"/></>,
    tooth: <><path d="M12 5c-2.4-2-6.7-2.3-8.1.5-1.2 2.3-.2 5.4.7 8.2l1.8 5.8c.4 1.4 2.2 1.5 2.8.1l1.6-4.3c.4-1 1.9-1 2.3 0l1.6 4.3c.6 1.4 2.4 1.3 2.8-.1l1.8-5.8c.9-2.8 1.9-5.9.7-8.2C18.7 2.7 14.4 3 12 5Z"/></>,
  };
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}

function NextAppointment({ appointment, loading, error }) {
  return <section className="next-appointment" aria-labelledby="next-title">
    <h2 id="next-title">Próxima consulta</h2>
    <div className="next-appointment__body">
      <div className="next-appointment__icon"><Icon name="calendar" size={36}/></div>
      <div className="next-appointment__copy">
        {loading ? <p>Carregando sua próxima consulta...</p> : error ? <p>Não foi possível carregar sua próxima consulta.</p> : appointment ? <>
          <strong>{appointment.servico}</strong>
          <span>{appointment.dentista} · {formatDate(appointment.dia)} às {appointment.horario}</span>
          <Link to="/paciente/agendamentos">Ver consulta <Icon name="arrow" size={17}/></Link>
        </> : <><strong>Você ainda não tem consultas agendadas.</strong><span>Seus próximos atendimentos aparecerão aqui.</span></>}
      </div>
    </div>
  </section>;
}

function formatDate(value) {
  if (!value) return '';
  const [year, month, day] = value.split('-');
  return `${day}/${month}/${year}`;
}

function AssistantCard({ onOpen, buttonRef }) {
  return <><section className="assistant-card" aria-labelledby="assistant-title">
    <span className="assistant-card__icon"><Icon name="sparkle" size={36}/></span>
    <div className="assistant-card__copy"><h2 id="assistant-title">Quer tirar uma dúvida?</h2><p>Converse com nosso assistente sobre saúde bucal.</p></div>
    <button ref={buttonRef} type="button" className="assistant-card__button" onClick={onOpen}>Conversar com a IA</button>
  </section><p className="patient-disclaimer">Orientações gerais. Não substitui uma avaliação odontológica.</p></>;
}

export default function PatientHome() {
  const [patient, setPatient] = useState(null);
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  const [assistantOpen, setAssistantOpen] = useState(false);
  const assistantButtonRef = useRef(null);

  function closeAssistant() {
    setAssistantOpen(false);
    requestAnimationFrame(() => assistantButtonRef.current?.focus());
  }

  useEffect(() => {
    let active = true;
    Promise.all([api.paciente(), api.agendamentos()])
      .then(([profile, items]) => { if (active) { setPatient(profile); setAppointments(items); } })
      .catch(() => { if (active) setError(true); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const today = new Date();
  const todayLocal = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  const next = appointments
    .filter(item => item.dia >= todayLocal && !['CANCELADO', 'REJEITADO'].includes(item.status))
    .sort((a, b) => `${a.dia} ${a.horario}`.localeCompare(`${b.dia} ${b.horario}`))[0];
  const firstName = patient?.nome?.trim().split(/\s+/)[0];

  return <main className="patient-home">
    <section className="patient-hero">
      <h1>Olá, {firstName || 'paciente'}</h1>
      <p>Como podemos cuidar do seu sorriso hoje?</p>
      <div className="patient-hero__actions">
        <Link className="patient-hero__primary" to="/paciente/agendar"><Icon name="calendarPlus" size={30}/>Agendar consulta</Link>
        <Link className="patient-hero__history" to="/paciente/agendamentos">Minhas consultas <Icon name="arrow" size={23}/></Link>
      </div>
    </section>

    <NextAppointment appointment={next} loading={loading} error={error}/>
    <AssistantCard onOpen={() => setAssistantOpen(true)} buttonRef={assistantButtonRef}/>
    <footer className="patient-footer"><span>Stavarengo &amp; Freitas <span aria-hidden="true">•</span> Clínica Odontológica</span><span>Contato da clínica em breve</span></footer>

    {assistantOpen && <AssistantDialog onClose={closeAssistant}/>}
  </main>;
}
