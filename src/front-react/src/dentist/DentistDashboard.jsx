import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { PageHeader, dateLabel } from '../secretary/SecretaryCommon.jsx';

function todayIso() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
}

export default function DentistDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState(false);
  useEffect(() => {
    let active = true;
    Promise.all([api.dentistaAgendamentos(), api.dentistaDisponibilidades()])
      .then(([appointments, availability]) => { if (active) setData({ appointments, availability }); })
      .catch(() => { if (active) setError(true); });
    return () => { active = false; };
  }, []);

  const today = todayIso();
  const pending = data?.appointments.filter(item => item.status === 'PENDENTE').sort((a, b) => `${a.dia} ${a.horario}`.localeCompare(`${b.dia} ${b.horario}`)) || [];
  const approved = data?.appointments.filter(item => item.status === 'APROVADO' && item.dia >= today) || [];
  const futureDays = data?.availability.filter(item => item.data >= today) || [];

  return <main className="secretary-page dentist-page">
    <PageHeader title="Painel do dentista" description="Acompanhe solicitações de consulta e seus horários de atendimento."/>
    {error && <p role="alert" className="secretary-error">Não foi possível carregar o painel.</p>}
    {!data ? !error && <p className="secretary-muted">Carregando painel...</p> : <>
      <div className="secretary-grid dentist-stats">
        <div className="secretary-panel secretary-stat"><span>Solicitações pendentes</span><strong>{pending.length}</strong><small>Aguardando sua resposta</small></div>
        <div className="secretary-panel secretary-stat"><span>Consultas hoje</span><strong>{approved.filter(item => item.dia === today).length}</strong><small>Atendimentos aprovados para hoje</small></div>
        <div className="secretary-panel secretary-stat"><span>Dias com horários abertos</span><strong>{futureDays.length}</strong><small>Datas futuras cadastradas</small></div>
      </div>
      <div className="dentist-quick-links"><Link to="/dentista/consultas"><strong>Consultas recebidas</strong><span>Revise pedidos e conclua atendimentos.</span><b>Acessar consultas →</b></Link><Link to="/dentista/pacientes"><strong>Meus pacientes</strong><span>Acesse os prontuários compartilhados.</span><b>Ver pacientes →</b></Link><Link to="/dentista/tratamentos"><strong>Tratamentos</strong><span>Registre planos e revisões.</span><b>Ver tratamentos →</b></Link><Link to="/dentista/horarios"><strong>Gerenciar horários</strong><span>Abra, altere ou remova dias de atendimento.</span><b>Configurar agenda →</b></Link></div>
      {pending.length > 0 && <section className="secretary-section"><div className="secretary-section__heading"><h2>Próximas solicitações</h2><Link className="secretary-link" to="/dentista/consultas">Ver todas</Link></div><div className="secretary-list">{pending.slice(0, 3).map(item => <article className="secretary-list-item" key={item.id}><div><strong>{item.paciente} · {item.servico}</strong><span>{dateLabel(item.dia)} às {item.horario}</span></div><span className="secretary-badge secretary-badge--pending">Pendente</span></article>)}</div></section>}
    </>}
  </main>;
}
