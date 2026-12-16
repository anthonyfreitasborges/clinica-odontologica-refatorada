import React, { useEffect, useState } from 'react';
import { Link, Navigate, NavLink, Route, Routes, useLocation, useNavigate } from 'react-router-dom';
import { api } from './api.js';
import { Login, Register } from './AuthPages.jsx';
import PatientHome, { Icon } from './PatientHome.jsx';
import AppointmentFlow from './AppointmentFlow.jsx';
import ConsultationsPage from './ConsultationsPage.jsx';
import TreatmentsPage from './TreatmentsPage.jsx';
import SecretaryLayout from './secretary/SecretaryLayout.jsx';
import SecretaryDashboard from './secretary/SecretaryDashboard.jsx';
import SecretaryPatients from './secretary/SecretaryPatients.jsx';
import SecretaryServices from './secretary/SecretaryServices.jsx';
import SecretaryDentists from './secretary/SecretaryDentists.jsx';
import SecretaryAppointments from './secretary/SecretaryAppointments.jsx';
import SecretaryEquipment from './secretary/SecretaryEquipment.jsx';
import SecretaryReport from './secretary/SecretaryReport.jsx';
import DentistLayout from './dentist/DentistLayout.jsx';
import DentistDashboard from './dentist/DentistDashboard.jsx';
import DentistAppointments from './dentist/DentistAppointments.jsx';
import DentistAvailability from './dentist/DentistAvailability.jsx';
import DentistPatients from './dentist/DentistPatients.jsx';
import DentistTreatments from './dentist/DentistTreatments.jsx';
import ClinicalChart from './clinical/ClinicalChart.jsx';

const home = { paciente: '/paciente', dentista: '/dentista', secretario: '/secretario' };
const initialUser = () => { try { const user = JSON.parse(sessionStorage.getItem('auth_user') || 'null'); return user?.token ? user : null; } catch { return null; } };

function Guard({ user, role, children }) {
  if (!user?.token) return <Navigate to="/login" replace />;
  if (user.perfil !== role) return <Navigate to={home[user.perfil] || '/login'} replace />;
  return children;
}

function Layout({ user, onLogout, children }) {
  const booking = useLocation().pathname === '/paciente/agendar';
  if (user.perfil === 'paciente') return <div className={`patient-frame${booking ? ' patient-frame--booking' : ''}`}>
    <header className="patient-header">
      <Link to="/paciente" className="patient-brand"><strong>Stavarengo &amp; Freitas</strong><span>CLÍNICA ODONTOLÓGICA</span></Link>
      <nav className="patient-nav" aria-label="Navegação do paciente">
        <NavLink to="/paciente" end>Início</NavLink><NavLink to="/paciente/agendamentos" className={booking ? 'active' : undefined}>Consultas</NavLink><NavLink to="/paciente/tratamentos">Tratamentos</NavLink>
      </nav>
      <div className="patient-account"><span className="patient-avatar" aria-label={`Conta de ${user.nome}`}>{user.nome?.trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase() || 'P'}</span><button type="button" onClick={onLogout}>Sair</button></div>
    </header>
    {children}
    {!booking && <nav className="patient-bottom-nav" aria-label="Navegação móvel do paciente">
      <NavLink to="/paciente" end><Icon name="home" size={25}/><span>Início</span></NavLink>
      <NavLink to="/paciente/agendamentos"><Icon name="calendar" size={25}/><span>Consultas</span></NavLink>
      <NavLink to="/paciente/tratamentos"><Icon name="tooth" size={25}/><span>Tratamentos</span></NavLink>
    </nav>}
  </div>;
  return <><header className="topbar"><Link to={home[user.perfil]} className="brand">Stavarengo & Freitas</Link><span>{user.nome}</span><button className="secondary" onClick={onLogout}>Sair</button></header><div className="container">{children}</div></>;
}

export default function App() {
  const [user, setUser] = useState(initialUser);
  const navigate = useNavigate();
  const logout = () => { sessionStorage.removeItem('auth_user'); setUser(null); navigate('/login'); };
  useEffect(() => {
    const expire = () => { setUser(null); navigate('/login', { replace: true }); };
    window.addEventListener('auth-expired', expire);
    return () => window.removeEventListener('auth-expired', expire);
  }, [navigate]);
  useEffect(() => {
    if (!user) return;
    let active = true;
    api.me().then(profile => {
      if (!active) return;
      setUser(current => current?.token ? { ...profile, token: current.token } : current);
    }).catch(() => {
      if (active) logout();
    });
    return () => { active = false; };
  }, []);
  const patient = (child) => <Guard user={user} role="paciente"><Layout user={user} onLogout={logout}>{child}</Layout></Guard>;
  return <Routes>
    <Route path="/" element={<Navigate to={user ? home[user.perfil] : '/login'} replace/>}/>
    <Route path="/login" element={user ? <Navigate to={home[user.perfil]} replace/> : <Login onLogin={setUser}/>}/>
    <Route path="/cadastro" element={user ? <Navigate to={home[user.perfil]} replace/> : <Register onLogin={setUser}/>}/>
    <Route path="/paciente" element={patient(<PatientHome/>)}/>
    <Route path="/paciente/agendar" element={patient(<AppointmentFlow/>)}/>
    <Route path="/paciente/agendamentos" element={patient(<ConsultationsPage/>)}/>
    <Route path="/paciente/tratamentos" element={patient(<TreatmentsPage/>)}/>
    <Route path="/paciente/historico" element={<Navigate to="/paciente/agendamentos" replace/>}/>
    <Route path="/dentista" element={<Guard user={user} role="dentista"><DentistLayout user={user} onLogout={logout}/></Guard>}>
      <Route index element={<DentistDashboard/>}/>
      <Route path="consultas" element={<DentistAppointments/>}/>
      <Route path="horarios" element={<DentistAvailability/>}/>
      <Route path="pacientes" element={<DentistPatients/>}/>
      <Route path="pacientes/:cpf" element={<ClinicalChart role="dentista"/>}/>
      <Route path="tratamentos" element={<DentistTreatments/>}/>
    </Route>
    <Route path="/secretario" element={<Guard user={user} role="secretario"><SecretaryLayout user={user} onLogout={logout}/></Guard>}>
      <Route index element={<SecretaryDashboard/>}/>
      <Route path="pacientes" element={<SecretaryPatients/>}/>
      <Route path="pacientes/:cpf/prontuario" element={<ClinicalChart role="secretario"/>}/>
      <Route path="servicos" element={<SecretaryServices/>}/>
      <Route path="dentistas" element={<SecretaryDentists/>}/>
      <Route path="agendamentos" element={<SecretaryAppointments/>}/>
      <Route path="equipamentos" element={<SecretaryEquipment/>}/>
      <Route path="indicadores" element={<SecretaryReport/>}/>
    </Route>
    <Route path="*" element={<Navigate to="/" replace/>}/>
  </Routes>;
}

