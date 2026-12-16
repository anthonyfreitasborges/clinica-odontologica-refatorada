import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { money } from './SecretaryCommon.jsx';
import { appointmentReport, equipmentReport } from './reportMetrics.js';
import './report.css';

const percentage = value => `${Number(value || 0).toFixed(1).replace('.', ',')}%`;
const currentMonth = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
};
const monthLabel = value => new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric', timeZone: 'UTC' })
  .format(new Date(`${value}-01T12:00:00Z`));

function Stat({ label, value, description }) {
  return <div className="secretary-panel report-stat"><span>{label}</span><strong>{value}</strong><small>{description}</small></div>;
}

function ServiceTable({ rows }) {
  if (!rows.length) return <p className="secretary-muted">Nenhum agendamento válido neste período.</p>;
  return <><div className="secretary-table-wrap report-desktop-table"><table className="secretary-table report-table"><thead><tr><th>Serviço</th><th>Agendamentos</th><th>Participação</th><th>Receita potencial</th></tr></thead><tbody>{rows.map(row => <tr key={row.name}><td>{row.name}</td><td>{row.count}</td><td>{percentage(row.share)}</td><td>{row.unpriced === row.count ? 'Não disponível' : `${money(row.revenue)}${row.unpriced ? '*' : ''}`}</td></tr>)}</tbody></table></div><div className="report-mobile-list">{rows.map(row => <article key={row.name}><strong>{row.name}</strong><div><span>{row.count} agendamento{row.count === 1 ? '' : 's'} · {percentage(row.share)}</span><b>{row.unpriced === row.count ? 'Sem preço' : `${money(row.revenue)}${row.unpriced ? '*' : ''}`}</b></div></article>)}</div></>;
}

function EquipmentTable({ items }) {
  if (!items.length) return <p className="secretary-muted">Nenhum equipamento cadastrado.</p>;
  return <><div className="secretary-table-wrap report-desktop-table"><table className="secretary-table report-table"><thead><tr><th>Item</th><th>Qtd. atual</th><th>Valor unitário</th><th>Valor total</th><th>Previsão mensal</th><th>Uso no período</th></tr></thead><tbody>{items.map(item => <tr key={item.id}><td>{item.nome}</td><td>{item.quantidade}</td><td>{money(item.valorUnitario)}</td><td>{money(item.quantidade * item.valorUnitario)}</td><td>{item.recorrente ? money(item.quantidadeMensal * item.valorUnitario) : '—'}</td><td>Sem registro</td></tr>)}</tbody></table></div><div className="report-mobile-list">{items.map(item => <article key={item.id}><strong>{item.nome}</strong><div><span>{item.quantidade} × {money(item.valorUnitario)}</span><b>{money(item.quantidade * item.valorUnitario)}</b></div>{item.recorrente && <small>Previsão mensal: {money(item.quantidadeMensal * item.valorUnitario)}</small>}<small>Uso no período: sem registro</small></article>)}</div></>;
}

export default function SecretaryReport() {
  const [appointments, setAppointments] = useState(null);
  const [services, setServices] = useState([]);
  const [clinicalRisk, setClinicalRisk] = useState(null);
  const [period, setPeriod] = useState(currentMonth);
  const [error, setError] = useState(false);
  const [equipment, setEquipment] = useState([]);

  useEffect(() => {
    let active = true;
    Promise.all([api.secretariaAgendamentos(), api.servicos()])
      .then(([visits, catalogue]) => {
        if (active) { setAppointments(visits); setServices(catalogue); }
      })
      .catch(() => { if (active) setError(true); });
    api.secretariaRiscoClinico().then(risk => { if (active) setClinicalRisk(risk); }).catch(() => {});
    api.secretariaEquipamentos().then(items => { if (active) setEquipment(items); })
      .catch(() => { if (active) setError(true); });
    return () => { active = false; };
  }, []);

  const periods = useMemo(() => [...new Set([currentMonth(), ...(appointments || []).map(item => item.dia?.slice(0, 7)).filter(Boolean)])].sort().reverse(), [appointments]);
  const visits = useMemo(() => appointmentReport(appointments || [], services, period), [appointments, services, period]);
  const inventory = equipmentReport(equipment);

  return <main className="secretary-page report-page">
    <header className="report-heading"><div><div className="report-heading__title"><h1>Indicadores</h1></div><p>Acompanhe os atendimentos, os valores e o inventário da clínica.</p></div><label className="report-period">Período<select value={period} onChange={event => setPeriod(event.target.value)}><option value="todos">Todos os períodos</option>{periods.map(month => <option value={month} key={month}>{monthLabel(month)}</option>)}</select></label></header>
    {error && <p role="alert" className="secretary-error">Não foi possível carregar os atendimentos. Tente novamente mais tarde.</p>}
    <section className="report-section" aria-labelledby="report-services-title">
      <h2 id="report-services-title">Atendimentos e serviços</h2>
      {appointments === null ? !error && <p className="secretary-muted">Carregando atendimentos...</p> : <>
        <div className="secretary-grid report-stats">
          <Stat label="Agendamentos considerados" value={visits.count} description="Exclui cancelados e recusados"/>
          <Stat label="Receita potencial" value={visits.unpriced ? `${money(visits.revenue)}*` : money(visits.revenue)} description="Estimativa, não representa pagamentos recebidos"/>
          <Stat label="Pacientes com alertas clínicos" value={clinicalRisk === null ? '—' : percentage(clinicalRisk)} description="Percentual geral; alergias ou medicamentos informados"/>
        </div>
        <div className="secretary-panel report-panel"><h3>Procura e receita por serviço</h3><ServiceTable rows={visits.rows}/><p className="report-footnote">{visits.unpriced ? `* ${visits.unpriced} agendamento${visits.unpriced === 1 ? '' : 's'} sem valor histórico. A soma inclui apenas valores registrados. ` : ''}Receita potencial não representa pagamentos recebidos.</p></div>
      </>}
    </section>
    <section className="report-section" aria-labelledby="report-equipment-title"><div className="report-section__heading"><h2 id="report-equipment-title">Equipamentos e materiais <small>Dados atuais</small></h2><Link to="/secretario/equipamentos">Gerenciar equipamentos →</Link></div>
      <div className="secretary-grid report-stats">
        <Stat label="Valor dos itens cadastrados" value={money(inventory.total)} description="Quantidade atual × valor unitário"/>
        <Stat label="Reposição mensal prevista" value={money(inventory.monthly)} description="Compras recorrentes cadastradas"/>
        <Stat label="Itens cadastrados" value={inventory.count} description="Equipamentos e materiais no inventário"/>
      </div>
      <div className="secretary-panel report-panel"><h3>Valores do inventário</h3><EquipmentTable items={equipment}/><p className="report-footnote">O sistema ainda não registra uso ou consumo. Inventário e previsão mensal não mudam com o período selecionado.</p></div>
    </section>
  </main>;
}
