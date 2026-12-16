import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { PageHeader } from './SecretaryCommon.jsx';

const emptyForm = { nome: '', email: '', cro: '', especialidade: '', senha: '' };

export default function SecretaryDentists() {
  const [dentists, setDentists] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    api.secretariaDentistas()
      .then(items => { if (active) setDentists(items); })
      .catch(() => { if (active) setError('Não foi possível carregar os dentistas.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    setSuccess('');
    try {
      const dentist = await api.secretariaCriarDentista({
        nome: form.nome.trim(),
        email: form.email.trim(),
        cro: form.cro.trim(),
        especialidade: form.especialidade.trim(),
        senha: form.senha,
      });
      setDentists(current => [...current, dentist].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')));
      setForm(emptyForm);
      setSuccess('Dentista cadastrado. Ele já pode entrar com o e-mail e a senha definidos.');
    } catch (cause) {
      setError(cause.status === 409 ? 'Este e-mail já está cadastrado.' : 'Não foi possível cadastrar. Confira os dados e tente novamente.');
    } finally {
      setBusy(false);
    }
  }

  return <main className="secretary-page">
    <PageHeader title="Dentistas" description="Cadastre os profissionais que terão acesso à clínica."/>
    {error && <p role="alert" className="secretary-error">{error}</p>}
    {success && <p role="status" className="secretary-success">{success}</p>}
    <div className="secretary-split">
      <section aria-label="Dentistas cadastrados">
        <h2>Profissionais ({dentists.length})</h2>
        {loading ? <p className="secretary-muted">Carregando dentistas...</p> : dentists.length ?
          <div className="secretary-list">{dentists.map(dentist => <article className="secretary-list-item" key={dentist.id}>
            <div><strong>{dentist.nome}</strong><span>CRO: {dentist.cro} · {dentist.especialidade || 'Especialidade não informada'}</span></div>
          </article>)}</div> : <p className="secretary-empty">Nenhum dentista cadastrado.</p>}
      </section>
      <form className="secretary-panel" onSubmit={submit}>
        <h2>Cadastrar dentista</h2>
        <div className="secretary-form-grid">
          <label className="secretary-field secretary-field--full">Nome<input required value={form.nome} onChange={event => setForm({ ...form, nome: event.target.value })}/></label>
          <label className="secretary-field">E-mail<input required type="email" autoComplete="off" value={form.email} onChange={event => setForm({ ...form, email: event.target.value })}/></label>
          <label className="secretary-field">CRO<input required value={form.cro} onChange={event => setForm({ ...form, cro: event.target.value })}/></label>
          <label className="secretary-field">Especialidade<input value={form.especialidade} onChange={event => setForm({ ...form, especialidade: event.target.value })}/></label>
          <label className="secretary-field">Senha inicial<input required type="password" minLength={8} autoComplete="new-password" value={form.senha} onChange={event => setForm({ ...form, senha: event.target.value })}/></label>
        </div>
        <div className="secretary-form-actions"><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Cadastrando...' : 'Cadastrar dentista'}</button></div>
      </form>
    </div>
  </main>;
}
