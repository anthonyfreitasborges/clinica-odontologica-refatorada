import { NavLink, Outlet } from 'react-router-dom';
import './secretary.css';

const links = [
  { to: '/secretario', label: 'Início', icon: 'home', end: true },
  { to: '/secretario/pacientes', label: 'Pacientes', icon: 'users' },
  { to: '/secretario/dentistas', label: 'Dentistas', icon: 'users' },
  { to: '/secretario/servicos', label: 'Serviços', icon: 'list' },
  { to: '/secretario/agendamentos', label: 'Consultas', icon: 'calendar' },
  { to: '/secretario/equipamentos', label: 'Equipamentos', icon: 'equipment' },
  { to: '/secretario/indicadores', label: 'Indicadores', icon: 'chart' },
];

function StaffIcon({ name }) {
  const paths = {
    home: <><path d="m3 11 9-8 9 8v9H3z"/><path d="M9 21v-7h6v7"/></>,
    users: <><circle cx="9" cy="8" r="3"/><path d="M3 20v-2a6 6 0 0 1 12 0v2zM17 5a3 3 0 0 1 0 6m1 4a5 5 0 0 1 3 5"/></>,
    list: <><path d="M8 6h13M8 12h13M8 18h13"/><path d="M3 6h.01M3 12h.01M3 18h.01"/></>,
    calendar: <><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4M17 3v4M3 10h18"/></>,
    equipment: <><rect x="3" y="7" width="18" height="13" rx="2"/><path d="M7 7V4h10v3M7 12h10M8 20v2m8-2v2"/></>,
    chart: <><path d="M4 20V11m6 9V5m6 15v-7m6 7H2"/></>,
  };
  return <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}

export default function SecretaryLayout({ user, onLogout }) {
  const initials = user.nome?.trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase() || 'S';
  return <div className="secretary-shell">
    <header className="secretary-header">
      <NavLink to="/secretario" className="secretary-brand"><strong>Stavarengo &amp; Freitas</strong><span>PAINEL DA SECRETARIA</span></NavLink>
      <nav className="secretary-nav" aria-label="Navegação da secretaria">
        {links.map(link => <NavLink key={link.to} to={link.to} end={link.end}>{link.label}</NavLink>)}
      </nav>
      <div className="secretary-user"><span className="secretary-avatar" title={user.nome}>{initials}</span><button type="button" onClick={onLogout}>Sair</button></div>
    </header>
    <Outlet/>
    <nav className="secretary-bottom-nav" aria-label="Navegação móvel da secretaria">
      {links.map(link => <NavLink key={link.to} to={link.to} end={link.end}><StaffIcon name={link.icon}/><span>{link.label}</span></NavLink>)}
    </nav>
  </div>;
}
