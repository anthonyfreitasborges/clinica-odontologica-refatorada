import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from './api.js';

function saveSession(user, onLogin, navigate) {
  sessionStorage.setItem('auth_user', JSON.stringify(user));
  onLogin(user);
  navigate(user.perfil === 'paciente' ? '/paciente' : user.perfil === 'dentista' ? '/dentista' : '/secretario', { replace: true });
}

export function Login({ onLogin }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', senha: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      saveSession(await api.login(form), onLogin, navigate);
    } catch {
      setError('Não foi possível entrar. Confira seu e-mail e sua senha.');
    } finally {
      setBusy(false);
    }
  }

  return <main className="login"><form className="card" onSubmit={submit}>
    <h1>Stavarengo &amp; Freitas</h1>
    <p>Odontologia · Acesso ao sistema</p>
    <label>E-mail<input type="email" autoComplete="username" required value={form.email} onChange={event => setForm({ ...form, email: event.target.value })}/></label>
    <label>Senha<input type="password" autoComplete="current-password" required value={form.senha} onChange={event => setForm({ ...form, senha: event.target.value })}/></label>
    {error && <p role="alert" className="error">{error}</p>}
    <button type="submit" disabled={busy}>{busy ? 'Entrando...' : 'Entrar'}</button>
    <p className="auth-switch">Não tem conta? <Link to="/cadastro">Cadastrar conta</Link></p>
  </form></main>;
}

export function Register({ onLogin }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({ nome: '', cpf: '', email: '', senha: '', confirmarSenha: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (form.senha !== form.confirmarSenha) {
      setError('As senhas precisam ser iguais.');
      return;
    }
    if (form.cpf.replace(/\D/g, '').length !== 11) {
      setError('Informe um CPF com 11 dígitos.');
      return;
    }
    setBusy(true);
    setError('');
    try {
      const user = await api.cadastrarConta({ nome: form.nome.trim(), cpf: form.cpf, email: form.email.trim(), senha: form.senha });
      saveSession(user, onLogin, navigate);
    } catch {
      setError('Não foi possível criar a conta. Verifique os dados ou use outro e-mail e CPF.');
    } finally {
      setBusy(false);
    }
  }

  return <main className="login login--register"><form className="card" onSubmit={submit}>
    <h1>Cadastrar conta</h1>
    <p>Crie seu acesso de paciente à clínica.</p>
    <label>Nome completo<input type="text" autoComplete="name" required maxLength="150" value={form.nome} onChange={event => setForm({ ...form, nome: event.target.value })}/></label>
    <label>CPF<input type="text" inputMode="numeric" autoComplete="off" required maxLength="14" placeholder="000.000.000-00" value={form.cpf} onChange={event => setForm({ ...form, cpf: event.target.value })}/></label>
    <label>E-mail<input type="email" autoComplete="email" required value={form.email} onChange={event => setForm({ ...form, email: event.target.value })}/></label>
    <div className="auth-password-fields">
      <label>Senha<input type="password" autoComplete="new-password" required minLength="8" value={form.senha} onChange={event => setForm({ ...form, senha: event.target.value })}/></label>
      <label>Confirmar senha<input type="password" autoComplete="new-password" required minLength="8" value={form.confirmarSenha} onChange={event => setForm({ ...form, confirmarSenha: event.target.value })}/></label>
    </div>
    {error && <p role="alert" className="error">{error}</p>}
    <button type="submit" disabled={busy}>{busy ? 'Cadastrando...' : 'Cadastrar conta'}</button>
    <p className="auth-switch">Já tem conta? <Link to="/login">Entrar</Link></p>
  </form></main>;
}
