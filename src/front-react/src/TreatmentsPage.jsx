import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from './api.js';
import './treatments-page.css';

const monthNames = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'];

function formatDate(value) {
  if (!value) return 'Data não informada';
  const [year, month, day] = value.split('-');
  return `${day} ${monthNames[Number(month) - 1]} ${year}`;
}

function TreatmentStatus({ status }) {
  const completed = status === 'CONCLUIDO';
  return <span className={`treatment-status treatment-status--${completed ? 'completed' : 'active'}`}>
    <span aria-hidden="true">{completed ? '✓' : '●'}</span>{completed ? 'Concluído' : status === 'INICIADO' ? 'Iniciado' : 'Em andamento'}
  </span>;
}

function TreatmentCard({ treatment, expanded, onToggle }) {
  const [showPrevious, setShowPrevious] = useState(false);
  const completed = treatment.status === 'CONCLUIDO';
  const lastReview = treatment.ultimaRevisao;
  const returnVisit = treatment.proximoRetorno;

  return <article className={`treatment-card${expanded ? ' treatment-card--expanded' : ''}${completed ? ' treatment-card--completed' : ''}`}>
    <button type="button" className="treatment-card__toggle" aria-expanded={expanded} aria-controls={`treatment-details-${treatment.id}`} onClick={onToggle}>
      <span className="treatment-card__identity"><strong>{treatment.nome}</strong><span>{treatment.descricao}<span className="treatment-card__dentist"> · {treatment.dentista}</span></span></span>
      <span className="treatment-card__right"><TreatmentStatus status={treatment.status}/><span className={`treatment-card__chevron${expanded ? ' is-open' : ''}`} aria-hidden="true">⌄</span></span>
    </button>
    <div className="treatment-card__summary">
      <span>Última revisão: {formatDate(lastReview?.dia)}</span>
      <span aria-hidden="true" className="treatment-card__divider">|</span>
      <span>{completed ? lastReview?.dia ? `Finalizado em ${formatDate(lastReview.dia)}` : 'Tratamento concluído' : `Próximo retorno: ${formatDate(returnVisit?.dia)}${returnVisit?.horario ? ` · ${returnVisit.horario}` : ''}`}</span>
    </div>
    <div id={`treatment-details-${treatment.id}`} className="treatment-card__details" hidden={!expanded}>
      <div className="treatment-card__review">
        <h2>{completed ? 'Última avaliação' : 'Última revisão'}</h2>
        <p>{lastReview?.descricao || 'Nenhuma revisão registrada.'}</p>
        {lastReview?.observacoes && <><h3>Observações do dentista</h3><p>{lastReview.observacoes}</p></>}
        {treatment.revisoesAnteriores?.length > 0 && <>
          <button type="button" className="treatment-card__previous" aria-expanded={showPrevious} onClick={() => setShowPrevious(value => !value)}>{showPrevious ? 'Ocultar revisões anteriores' : 'Ver revisões anteriores'} →</button>
          {showPrevious && <ul className="treatment-card__previous-list">{treatment.revisoesAnteriores.map(review => <li key={review.dia}><strong>{formatDate(review.dia)}</strong> · {review.descricao}</li>)}</ul>}
        </>}
      </div>
      <div className="treatment-card__appointment">
        {completed ? <><h2>Tratamento concluído</h2><strong>{lastReview?.dia ? formatDate(lastReview.dia) : 'Sem revisão registrada'}</strong><p>Consulte seus atendimentos anteriores em Consultas.</p></> : <><h2>Próximo retorno</h2><strong>{formatDate(returnVisit?.dia)}{returnVisit?.horario ? ` · ${returnVisit.horario}` : ''}</strong><span className="treatment-card__scheduled">Retorno previsto</span></>}
        <Link to="/paciente/agendamentos">{completed ? 'Ver consultas' : 'Ver consulta'} →</Link>
      </div>
    </div>
  </article>;
}

export default function TreatmentsPage() {
  const [items, setItems] = useState([]);
  const [filter, setFilter] = useState('all');
  const [expandedId, setExpandedId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);

  useEffect(() => {
    let active = true;
    api.tratamentos().then(data => { if (active) { setItems(data); setExpandedId(data[0]?.id ?? null); } })
      .catch(() => { if (active) setError(true); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const activeCount = items.filter(item => item.status === 'INICIADO' || item.status === 'EM_ANDAMENTO').length;
  const completedCount = items.filter(item => item.status === 'CONCLUIDO').length;
  const tabs = [
    { id: 'all', label: 'Todos', count: items.length },
    { id: 'active', label: 'Em andamento', count: activeCount },
    { id: 'completed', label: 'Concluídos', count: completedCount },
  ];
  const visible = useMemo(() => items.filter(item => filter === 'all' || (filter === 'active' ? item.status !== 'CONCLUIDO' : item.status === 'CONCLUIDO')), [items, filter]);

  function selectFilter(next) {
    setFilter(next);
    const first = items.find(item => next === 'all' || (next === 'active' ? item.status !== 'CONCLUIDO' : item.status === 'CONCLUIDO'));
    setExpandedId(first?.id ?? null);
  }

  return <main className="treatments-page">
    <header className="treatments-page__heading"><h1>Meus tratamentos</h1><p>Acompanhe cada tratamento e seus próximos retornos.</p></header>
    <div className="treatments-tabs" role="tablist" aria-label="Filtrar tratamentos">
      {tabs.map(tab => <button key={tab.id} type="button" role="tab" aria-selected={filter === tab.id} onClick={() => selectFilter(tab.id)}>{tab.label} ({tab.count})</button>)}
    </div>
    <section className="treatments-list" aria-label="Tratamentos">
      {loading ? <p className="treatments-empty">Carregando tratamentos...</p> : error ? <p role="alert" className="treatments-empty">Não foi possível carregar os tratamentos.</p> : visible.length ? visible.map(item => <TreatmentCard key={item.id} treatment={item} expanded={expandedId === item.id} onToggle={() => setExpandedId(value => value === item.id ? null : item.id)}/>) : <p className="treatments-empty">{items.length ? 'Nenhum tratamento encontrado neste filtro.' : 'Nenhum tratamento cadastrado no momento.'}</p>}
    </section>
    <footer className="treatments-page__footer">Informações atualizadas pela equipe da clínica.</footer>
  </main>;
}
