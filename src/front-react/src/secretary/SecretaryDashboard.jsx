import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { PageHeader, dateLabel } from './SecretaryCommon.jsx';

export default function SecretaryDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    let active = true;
    Promise.all([api.secretariaAgendamentos(), api.servicos()])
      .then(([appointments, services]) => { if (active) setData({ appointments, services }); })
      .catch(() => { if (active) setError(true); });
    return () => { active = false; };
  }, []);

  const today = new Date();
  const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  const upcoming = data?.appointments.filter(item => item.dia >= todayKey && !['CANCELADO', 'REJEITADO'].includes(item.status))
    .sort((a, b) => `${a.dia} ${a.horario}`.localeCompare(`${b.dia} ${b.horario}`)) || [];

  return <main className="secretary-page">
    <PageHeader title="Painel da secretaria" description="Acompanhe a rotina da clínica e acesse os cadastros."/>
    {error && <p role="alert" className="secretary-error">Não foi possível carregar o painel.</p>}
    {!data ? !error && <p className="secretary-muted">Carregando painel...</p> : <>
      <div className="secretary-grid">
        <div className="secretary-panel secretary-stat"><span>Consultas hoje</span><strong>{upcoming.filter(item => item.dia === todayKey).length}</strong><small>Atendimentos previstos para hoje</small></div>
        <div className="secretary-panel secretary-stat"><span>Aguardando aprovação</span><strong>{data.appointments.filter(item => item.status === 'PENDENTE').length}</strong><small>Confirmação realizada pelo dentista</small></div>
        <div className="secretary-panel secretary-stat"><span>Serviços cadastrados</span><strong>{data.services.length}</strong><small>Opções no catálogo da clínica</small></div>
      </div>
      <div className="secretary-quick-links">
        <Link to="/secretario/pacientes">Pacientes <span>Buscar, cadastrar e atualizar fichas</span></Link>
        <Link to="/secretario/servicos">Serviços <span>Gerenciar preços e profissionais</span></Link>
        <Link to="/secretario/indicadores">Indicadores <span>Consultar dados da clínica</span></Link>
      </div>
      {upcoming.length > 0 && <section className="secretary-section" aria-labelledby="secretary-upcoming-title">
        <div className="secretary-section__heading"><h2 id="secretary-upcoming-title">Próximas consultas</h2><Link className="secretary-link" to="/secretario/agendamentos">Ver todas</Link></div>
        <div className="secretary-list">{upcoming.slice(0, 3).map(item => <article className="secretary-list-item" key={item.id}><div><strong>{item.paciente || 'Paciente'} · {item.servico}</strong><span>{dateLabel(item.dia)} às {item.horario} · {item.dentista}</span></div><span className={`secretary-badge${item.status === 'PENDENTE' ? ' secretary-badge--pending' : ' secretary-badge--active'}`}>{item.status === 'PENDENTE' ? 'Pendente' : 'Aprovada'}</span></article>)}</div>
      </section>}
    </>}
  </main>;
}
