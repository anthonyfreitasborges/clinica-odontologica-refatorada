import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { PageHeader } from '../secretary/SecretaryCommon.jsx';
import '../clinical/clinical.css';

const normalize = value => String(value || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('pt-BR');

export default function DentistPatients() {
  const [patients, setPatients] = useState([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  useEffect(() => { let active = true; api.dentistaPacientes().then(items => { if (active) setPatients(items); }).catch(() => { if (active) setError(true); }).finally(() => { if (active) setLoading(false); }); return () => { active = false; }; }, []);
  const visible = useMemo(() => patients.filter(item => normalize(item.nome).includes(normalize(query.trim()))), [patients, query]);
  return <main className="secretary-page dentist-page">
    <PageHeader title="Meus pacientes" description="Consulte o prontuário dos pacientes que você já atendeu."/>
    <label className="secretary-field dentist-patient-search">Buscar por nome<input type="search" placeholder="Nome do paciente" value={query} onChange={event => setQuery(event.target.value)}/></label>
    {error && <p role="alert" className="secretary-error">Não foi possível carregar os pacientes.</p>}
    {loading ? <p className="secretary-muted">Carregando pacientes...</p> : visible.length ? <div className="secretary-list">{visible.map(item => <article className="secretary-list-item" key={item.cpf}><div><strong>{item.nome}</strong><span>CPF {item.cpf} · {item.email || 'Sem e-mail'}</span></div><Link className="secretary-button" to={`/dentista/pacientes/${encodeURIComponent(item.cpf)}`}>Abrir ficha</Link></article>)}</div> : <p className="secretary-empty">{query ? 'Nenhum paciente encontrado.' : 'Nenhum atendimento realizado ainda.'}</p>}
  </main>;
}
