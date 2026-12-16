import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { ConfirmDialog, PageHeader, money } from './SecretaryCommon.jsx';

function ServiceForm({ initial, dentists, busy, error, onCancel, onSave }) {
  const [form, setForm] = useState({ nome: initial?.nome || '', preco: String(initial?.preco ?? ''), duracao: initial?.duracao || '', descricao: initial?.descricao || '', orientacoesPaciente: initial?.orientacoesPaciente || '', dentistas: initial?.dentistas?.map(item => Number(item.id)) || [] });
  function submit(event) {
    event.preventDefault();
    onSave({ nome: form.nome.trim(), preco: Number(form.preco), duracao: form.duracao.trim(), descricao: form.descricao.trim(), orientacoesPaciente: form.orientacoesPaciente.trim(), dentistas: form.dentistas.map(id => ({ id })) });
  }
  function toggleDentist(id) { setForm(current => ({ ...current, dentistas: current.dentistas.includes(id) ? current.dentistas.filter(value => value !== id) : [...current.dentistas, id] })); }
  return <form className="secretary-panel" onSubmit={submit}>
    <h2>{initial ? 'Editar serviço' : 'Cadastrar serviço'}</h2>
    <div className="secretary-form-grid">
      <label className="secretary-field secretary-field--full">Nome do serviço<input required value={form.nome} onChange={event => setForm({ ...form, nome: event.target.value })}/></label>
      <label className="secretary-field">Preço (R$)<input type="number" required min="0.01" step="0.01" value={form.preco} onChange={event => setForm({ ...form, preco: event.target.value })}/></label>
      <label className="secretary-field">Duração estimada<input required placeholder="Ex.: 45 min" value={form.duracao} onChange={event => setForm({ ...form, duracao: event.target.value })}/></label>
      <label className="secretary-field secretary-field--full">Descrição<textarea value={form.descricao} onChange={event => setForm({ ...form, descricao: event.target.value })}/></label>
      <label className="secretary-field secretary-field--full">Orientações para o paciente<textarea value={form.orientacoesPaciente} onChange={event => setForm({ ...form, orientacoesPaciente: event.target.value })}/></label>
    </div>
    <div className="secretary-form-section"><h3>Profissionais vinculados</h3>{dentists.length ? <div className="secretary-checkboxes">{dentists.map(dentist => <label key={dentist.id}><input type="checkbox" checked={form.dentistas.includes(Number(dentist.id))} onChange={() => toggleDentist(Number(dentist.id))}/>{dentist.nome}</label>)}</div> : <p className="secretary-muted">Nenhum profissional cadastrado.</p>}</div>
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-form-actions"><button type="button" className="secretary-button--secondary" onClick={onCancel}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Salvando...' : 'Salvar serviço'}</button></div>
  </form>;
}

export default function SecretaryServices() {
  const [services, setServices] = useState([]);
  const [dentists, setDentists] = useState([]);
  const [selected, setSelected] = useState(null);
  const [mode, setMode] = useState('view');
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [confirm, setConfirm] = useState(false);

  useEffect(() => {
    let active = true;
    Promise.all([api.servicos(), api.secretariaDentistas()])
      .then(([items, people]) => { if (active) { setServices(items); setDentists(people); } })
      .catch(() => { if (active) setError('Não foi possível carregar os serviços.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  async function save(payload) {
    setBusy(true); setError(''); setSuccess('');
    try {
      const service = mode === 'edit' ? await api.secretariaAtualizarServico(selected.id, payload) : await api.secretariaCriarServico(payload);
      setServices(current => [...current.filter(item => item.id !== service.id), service].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')));
      setSelected(service); setMode('view'); setSuccess('Serviço salvo.');
    } catch { setError('Não foi possível salvar o serviço. Confira os dados e os profissionais vinculados.'); }
    finally { setBusy(false); }
  }

  async function remove() {
    if (!selected) return;
    setBusy(true); setError(''); setSuccess('');
    try {
      await api.secretariaExcluirServico(selected.id);
      setServices(current => current.filter(item => item.id !== selected.id));
      setSelected(null); setConfirm(false); setSuccess('Serviço excluído.');
    } catch { setError('Não foi possível excluir o serviço. Verifique se há consultas vinculadas.'); setConfirm(false); }
    finally { setBusy(false); }
  }

  return <main className="secretary-page">
    <PageHeader title="Serviços" description="Atualize o catálogo de atendimentos da clínica." action={<button type="button" className="secretary-button" onClick={() => { setMode('create'); setSelected(null); setError(''); setSuccess(''); }}>Cadastrar serviço</button>}/>
    {success && <p role="status" className="secretary-success">{success}</p>}
    {error && mode === 'view' && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-split">
      <section aria-label="Catálogo de serviços"><h2>Catálogo ({services.length})</h2>{loading ? <p className="secretary-muted">Carregando serviços...</p> : services.length ? <div className="secretary-list">{services.map(service => <article className="secretary-list-item" key={service.id}><div><strong>{service.nome}</strong><span>{money(service.preco)} · {service.duracao || 'Duração não informada'}</span></div><button type="button" className="secretary-button--secondary" onClick={() => { setSelected(service); setMode('view'); setError(''); }}>Abrir serviço</button></article>)}</div> : <p className="secretary-empty">Nenhum serviço cadastrado.</p>}</section>
      <section aria-label="Detalhes do serviço">
        {mode === 'create' || mode === 'edit' ? <ServiceForm key={mode === 'edit' ? selected.id : 'new'} initial={mode === 'edit' ? selected : null} dentists={dentists} busy={busy} error={error} onCancel={() => { setMode('view'); setError(''); }} onSave={save}/> : selected ? <div className="secretary-panel"><h2>{selected.nome}</h2><dl className="secretary-details"><div><dt>Preço</dt><dd>{money(selected.preco)}</dd></div><div><dt>Duração</dt><dd>{selected.duracao || 'Não informada'}</dd></div><div><dt>Descrição</dt><dd>{selected.descricao || 'Não informada'}</dd></div><div><dt>Orientações</dt><dd>{selected.orientacoesPaciente || 'Não informadas'}</dd></div><div><dt>Profissionais</dt><dd>{selected.dentistas?.map(item => item.nome).join(', ') || 'Nenhum vínculo'}</dd></div></dl><div className="secretary-card-actions"><button type="button" className="secretary-button" onClick={() => setMode('edit')}>Editar serviço</button><button type="button" className="secretary-button--danger" onClick={() => setConfirm(true)}>Excluir</button></div></div> : null}
      </section>
    </div>
    {confirm && <ConfirmDialog title="Excluir serviço?" message={`O serviço ${selected.nome} será removido do catálogo. Esta ação não pode ser desfeita.`} busy={busy} onCancel={() => setConfirm(false)} onConfirm={remove}/>}
  </main>;
}
