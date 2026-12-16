import { NavLink, Outlet } from 'react-router-dom';
import '../secretary/secretary.css';
import './dentist.css';

const links = [
  { to: '/dentista', label: 'Início', icon: 'home', end: true },
  { to: '/dentista/consultas', label: 'Consultas', icon: 'calendar' },
  { to: '/dentista/pacientes', label: 'Pacientes', icon: 'users' },
  { to: '/dentista/tratamentos', label: 'Tratamentos', icon: 'tooth' },
  { to: '/dentista/horarios', label: 'Horários', icon: 'clock' },
];

function Icon({ name }) {
  const paths = {
    home: <><path d="m3 11 9-8 9 8v9H3z"/><path d="M9 21v-7h6v7"/></>,
    calendar: <><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4M17 3v4M3 10h18"/></>,
    users: <><circle cx="9" cy="8" r="3"/><path d="M3 20v-2a6 6 0 0 1 12 0v2zM17 5a3 3 0 0 1 0 6m1 4a5 5 0 0 1 3 5"/></>,
    tooth: <path d="M4 8c-1-4 2-6 5-5l3 1 3-1c3-1 6 1 5 5l-3 12c-.3 1.4-2.2 1.5-2.7.2L12 14l-2.3 6.2c-.5 1.3-2.4 1.2-2.7-.2z"/>,
    clock: <><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></>,
  };
  return <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}

export default function DentistLayout({ user, onLogout }) {
  const initials = user.nome?.trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase() || 'D';
  return <div className="secretary-shell dentist-shell">
    <header className="secretary-header">
      <NavLink to="/dentista" className="secretary-brand"><strong>Stavarengo &amp; Freitas</strong><span>PAINEL DO DENTISTA</span></NavLink>
      <nav className="secretary-nav" aria-label="Navegação do dentista">{links.map(link => <NavLink key={link.to} to={link.to} end={link.end}>{link.label}</NavLink>)}</nav>
      <div className="secretary-user"><span className="secretary-avatar" title={user.nome}>{initials}</span><button type="button" onClick={onLogout}>Sair</button></div>
    </header>
    <Outlet/>
    <nav className="secretary-bottom-nav" aria-label="Navegação móvel do dentista">{links.map(link => <NavLink key={link.to} to={link.to} end={link.end}><Icon name={link.icon}/><span>{link.label}</span></NavLink>)}</nav>
  </div>;
}
