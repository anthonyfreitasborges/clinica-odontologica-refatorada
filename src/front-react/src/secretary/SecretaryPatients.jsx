import { useEffect, useRef, useState } from 'react';
import { api } from '../api.js';
import { ConfirmDialog, PageHeader } from './SecretaryCommon.jsx';
import { useNavigate } from 'react-router-dom';

const emptyPatient = {
  nome: '', cpf: '', nascimento_iso: '', sexo: '', rg: '', estado_civil: '', profissao: '',
  tel_principal: '', email: '', pref_contato: '', cep: '', logradouro: '', numero: '',
  complemento: '', bairro: '', cidade: '', uf: '', convenio: '', carteirinha: '',
  alergias: '', medicamentos: '', obs_clinicas: '',
};

const fields = [
  { key: 'nome', label: 'Nome completo', required: true, full: true },
  { key: 'cpf', label: 'CPF', required: true, inputMode: 'numeric' },
  { key: 'nascimento_iso', label: 'Data de nascimento', type: 'date' },
  { key: 'email', label: 'E-mail', type: 'email' },
  { key: 'tel_principal', label: 'Telefone principal', type: 'tel' },
];
const additionalFields = [
  { key: 'sexo', label: 'Sexo' },
  { key: 'rg', label: 'RG' },
  { key: 'estado_civil', label: 'Estado civil' },
  { key: 'profissao', label: 'Profissão' },
  { key: 'pref_contato', label: 'Preferência de contato' },
];
const addressFields = [
  { key: 'cep', label: 'CEP' }, { key: 'logradouro', label: 'Logradouro', full: true },
  { key: 'numero', label: 'Número' }, { key: 'complemento', label: 'Complemento' },
  { key: 'bairro', label: 'Bairro' }, { key: 'cidade', label: 'Cidade' }, { key: 'uf', label: 'UF' },
];
const clinicalFields = [
  { key: 'convenio', label: 'Convênio' }, { key: 'carteirinha', label: 'Carteirinha' },
  { key: 'alergias', label: 'Alergias', area: true, full: true },
  { key: 'medicamentos', label: 'Medicamentos em uso', area: true, full: true },
  { key: 'obs_clinicas', label: 'Observações clínicas', area: true, full: true },
];

function toInputDate(value) {
  if (!value) return '';
  const match = value.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);
  return match ? `${match[3]}-${match[2]}-${match[1]}` : value;
}

function PatientFields({ definitions, form, setForm, editing }) {
  return <div className="secretary-form-grid">{definitions.map(field => <label className={`secretary-field${field.full ? ' secretary-field--full' : ''}`} key={field.key}>{field.label}
    {field.area ? <textarea value={form[field.key] || ''} onChange={event => setForm({ ...form, [field.key]: event.target.value })}/> : <input type={field.type || 'text'} inputMode={field.inputMode} required={field.required} disabled={field.key === 'cpf' && editing} maxLength={field.key === 'cpf' ? 14 : field.key === 'uf' ? 2 : undefined} value={form[field.key] || ''} onChange={event => setForm({ ...form, [field.key]: event.target.value })}/>}
  </label>)}</div>;
}

function PatientForm({ initial, editing, busy, error, onCancel, onSave }) {
  const [form, setForm] = useState({ ...emptyPatient, ...initial, nascimento_iso: toInputDate(initial?.nascimento_iso) });
  const [validationError, setValidationError] = useState('');
  function submit(event) {
    event.preventDefault();
    if (form.cpf.replace(/\D/g, '').length !== 11) { setValidationError('Informe um CPF com 11 dígitos.'); return; }
    setValidationError('');
    const payload = { ...form, cpf: form.cpf.replace(/\D/g, ''), nascimento_iso: form.nascimento_iso || null };
    if (!editing && payload.nascimento_iso) payload.nascimento_iso = payload.nascimento_iso.split('-').reverse().join('/');
    onSave(payload);
  }
  return <form className="secretary-panel" onSubmit={submit}>
    <h2>{editing ? 'Editar paciente' : 'Cadastrar paciente'}</h2>
    <PatientFields definitions={fields} form={form} setForm={setForm} editing={editing}/>
    <details className="secretary-form-section"><summary>Informações adicionais</summary><PatientFields definitions={additionalFields} form={form} setForm={setForm} editing={editing}/></details>
    <details className="secretary-form-section"><summary>Endereço</summary><PatientFields definitions={addressFields} form={form} setForm={setForm} editing={editing}/></details>
    <details className="secretary-form-section"><summary>Convênio e informações clínicas</summary><PatientFields definitions={clinicalFields} form={form} setForm={setForm} editing={editing}/></details>
    {validationError && <p role="alert" className="secretary-error">{validationError}</p>}
    {error && <p role="alert" className="secretary-error">{error}</p>}
    <div className="secretary-form-actions"><button type="button" className="secretary-button--secondary" onClick={onCancel}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Salvando...' : 'Salvar paciente'}</button></div>
  </form>;
}

function PatientCreateDialog({ busy, error, onCancel, onSave }) {
  const dialogRef = useRef(null);
  const [form, setForm] = useState({ nome: '', cpf: '', nascimento_iso: '', tel_principal: '', email: '', senha: '' });
  const [showPassword, setShowPassword] = useState(false);
  const [validationError, setValidationError] = useState('');

  useEffect(() => {
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const onKeyDown = event => {
      if (event.key === 'Escape' && !busy) onCancel();
      if (event.key !== 'Tab') return;
      const elements = [...dialogRef.current.querySelectorAll('button:not(:disabled), input:not(:disabled)')];
      if (event.shiftKey && document.activeElement === elements[0]) { event.preventDefault(); elements.at(-1)?.focus(); }
      else if (!event.shiftKey && document.activeElement === elements.at(-1)) { event.preventDefault(); elements[0]?.focus(); }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => { document.body.style.overflow = previousOverflow; document.removeEventListener('keydown', onKeyDown); };
  }, [busy, onCancel]);

  function update(key, value) { setForm(current => ({ ...current, [key]: value })); }
  function submit(event) {
    event.preventDefault();
    const cpf = form.cpf.replace(/\D/g, '');
    const phone = form.tel_principal.replace(/\D/g, '');
    if (cpf.length !== 11) { setValidationError('Informe um CPF com 11 dígitos.'); return; }
    if (phone.length < 10 || phone.length > 11) { setValidationError('Informe um telefone com DDD.'); return; }
    if (form.senha.length < 8) { setValidationError('A senha deve ter ao menos 8 caracteres.'); return; }
    setValidationError('');
    onSave({
      nome: form.nome.trim(), cpf, nascimento_iso: form.nascimento_iso.split('-').reverse().join('/'),
      tel_principal: form.tel_principal.trim(), email: form.email.trim().toLowerCase(), senha: form.senha,
    });
  }

  return <div className="secretary-overlay secretary-patient-overlay" onMouseDown={event => { if (event.target === event.currentTarget && !busy) onCancel(); }}>
    <section ref={dialogRef} className="secretary-patient-dialog" role="dialog" aria-modal="true" aria-labelledby="secretary-create-title" aria-describedby="secretary-create-description">
      <header className="secretary-patient-dialog__header">
        <div><h2 id="secretary-create-title">Cadastrar paciente</h2><p id="secretary-create-description">Preencha os dados para criar o cadastro do paciente.</p></div>
        <button type="button" className="secretary-patient-dialog__close" aria-label="Fechar cadastro" onClick={onCancel} disabled={busy}>×</button>
      </header>
      <form onSubmit={submit}>
        <div className="secretary-patient-dialog__fields">
          <label className="secretary-field secretary-field--full"><span>Nome completo <b aria-hidden="true">*</b></span><input autoFocus required autoComplete="name" placeholder="Digite o nome completo do paciente" value={form.nome} onChange={event => update('nome', event.target.value)}/></label>
          <label className="secretary-field"><span>CPF <b aria-hidden="true">*</b></span><input required inputMode="numeric" maxLength="14" placeholder="000.000.000-00" value={form.cpf} onChange={event => update('cpf', event.target.value)}/></label>
          <label className="secretary-field"><span>Data de nascimento <b aria-hidden="true">*</b></span><input required type="date" max={new Date().toISOString().slice(0, 10)} value={form.nascimento_iso} onChange={event => update('nascimento_iso', event.target.value)}/></label>
          <label className="secretary-field"><span>Telefone <b aria-hidden="true">*</b></span><input required type="tel" autoComplete="tel" inputMode="tel" placeholder="(00) 00000-0000" value={form.tel_principal} onChange={event => update('tel_principal', event.target.value)}/></label>
          <label className="secretary-field"><span>E-mail <b aria-hidden="true">*</b></span><input required type="email" autoComplete="email" placeholder="Digite o e-mail do paciente" value={form.email} onChange={event => update('email', event.target.value)}/></label>
          <label className="secretary-field secretary-field--full"><span>Senha <b aria-hidden="true">*</b></span><span className="secretary-password-input"><input required type={showPassword ? 'text' : 'password'} autoComplete="new-password" minLength="8" placeholder="Ao menos 8 caracteres" value={form.senha} onChange={event => update('senha', event.target.value)}/><button type="button" aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'} aria-pressed={showPassword} onClick={() => setShowPassword(value => !value)}><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/></svg></button></span><small>Senha para acesso ao portal do paciente.</small></label>
        </div>
        {(validationError || error) && <p role="alert" className="secretary-error">{validationError || error}</p>}
        <footer className="secretary-patient-dialog__footer"><span><strong>*</strong> Campos obrigatórios</span><div><button type="button" className="secretary-button--secondary" onClick={onCancel} disabled={busy}>Cancelar</button><button type="submit" className="secretary-button" disabled={busy}>{busy ? 'Salvando...' : 'Salvar paciente'}</button></div></footer>
      </form>
    </section>
  </div>;
}

function PatientDetails({ patient, onEdit, onOpenChart, onInactivate, onDelete }) {
  const detailFields = [
    ['CPF', patient.cpf], ['Status', patient.ativo ? 'Ativo' : 'Inativo'],
    ['E-mail', patient.email], ['Telefone', patient.tel_principal],
    ['Nascimento', patient.nascimento_iso], ['Convênio', patient.convenio],
    ['Endereço', [patient.logradouro, patient.numero, patient.bairro, patient.cidade, patient.uf].filter(Boolean).join(', ')],
    ['Alergias', patient.alergias], ['Medicamentos', patient.medicamentos],
    ['Observações clínicas', patient.obs_clinicas],
  ];
  return <section className="secretary-panel" aria-labelledby="secretary-patient-title">
    <h2 id="secretary-patient-title">{patient.nome}</h2>
    <dl className="secretary-details">{detailFields.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value || 'Não informado'}</dd></div>)}</dl>
    <div className="secretary-card-actions"><button type="button" className="secretary-button" onClick={onOpenChart}>Abrir prontuário</button><button type="button" className="secretary-button--secondary" onClick={onEdit}>Editar cadastro</button>{patient.ativo && <button type="button" className="secretary-button--secondary" onClick={onInactivate}>Inativar</button>}<button type="button" className="secretary-button--danger" onClick={onDelete}>Excluir</button></div>
  </section>;
}

export default function SecretaryPatients() {
  const navigate = useNavigate();
  const [query, setQuery] = useState({ nome: '', cpf: '' });
  const [results, setResults] = useState([]);
  const [selected, setSelected] = useState(null);
  const [mode, setMode] = useState('view');
  const [searched, setSearched] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [confirm, setConfirm] = useState(null);

  async function search(event) {
    event?.preventDefault();
    setError(''); setSuccess(''); setBusy(true);
    try {
      const found = await api.secretariaBuscarPacientes(query);
      setResults(found); setSearched(true); setSelected(null); setMode('view');
    } catch { setError('Não foi possível buscar os pacientes.'); }
    finally { setBusy(false); }
  }

  async function save(payload) {
    setError(''); setSuccess(''); setBusy(true);
    try {
      const patient = mode === 'edit' ? await api.secretariaAtualizarPaciente(selected.cpf, payload) : await api.secretariaCriarPaciente(payload);
      setSelected(patient); setResults(current => [...current.filter(item => item.cpf !== patient.cpf), patient]);
      setSearched(true); setMode('view'); setSuccess('Ficha do paciente salva.');
    } catch { setError('Não foi possível salvar. Confira os dados e verifique se o CPF já está cadastrado.'); }
    finally { setBusy(false); }
  }

  async function confirmAction() {
    if (!selected || !confirm) return;
    setBusy(true); setError(''); setSuccess('');
    try {
      if (confirm === 'inativar') {
        await api.secretariaInativarPaciente(selected.cpf);
        const updated = { ...selected, ativo: false };
        setSelected(updated); setResults(current => current.map(item => item.cpf === updated.cpf ? updated : item));
        setSuccess('Paciente inativado.');
      } else {
        await api.secretariaExcluirPaciente(selected.cpf);
        setResults(current => current.filter(item => item.cpf !== selected.cpf));
        setSelected(null); setSuccess('Paciente excluído.');
      }
      setConfirm(null);
    } catch (cause) { setError(confirm === 'excluir' && (cause.status === 409 || cause.message?.includes('histórico clínico'))
      ? 'Este paciente possui consultas ou prontuário. Inative o cadastro para preservar o histórico.'
      : 'Não foi possível concluir a operação.'); setConfirm(null); }
    finally { setBusy(false); }
  }

  return <main className="secretary-page">
    <PageHeader title="Pacientes" description="Consulte, cadastre e atualize as fichas dos pacientes." action={<button type="button" className="secretary-button" onClick={() => { setMode('create'); setError(''); setSuccess(''); }}><span aria-hidden="true">＋</span>Cadastrar paciente</button>}/>
    {success && <p role="status" className="secretary-success">{success}</p>}
    {error && mode === 'view' && <p role="alert" className="secretary-error">{error}</p>}
    <form className="secretary-toolbar" onSubmit={search}>
      <label className="secretary-field">Buscar por nome<input value={query.nome} onChange={event => setQuery({ ...query, nome: event.target.value, cpf: '' })} placeholder="Ao menos 2 letras"/></label>
      <label className="secretary-field">Ou por CPF<input inputMode="numeric" maxLength="14" value={query.cpf} onChange={event => setQuery({ ...query, cpf: event.target.value, nome: '' })} placeholder="11 dígitos"/></label>
      <button type="submit" className="secretary-button" disabled={busy || (!query.cpf && query.nome.trim().length < 2)}>Buscar</button>
    </form>
    <div className="secretary-split">
      <section aria-label="Resultados da busca">
        <h2>Resultados</h2>
        {results.length ? <div className="secretary-list">{results.map(patient => <article className="secretary-list-item" key={patient.cpf}><div><strong>{patient.nome}</strong><span>{patient.cpf} · {patient.email || 'Sem e-mail'} · {patient.ativo ? 'Ativo' : 'Inativo'}</span></div><button type="button" className="secretary-button--secondary" onClick={() => { setSelected(patient); setMode('view'); setError(''); }}>Abrir ficha</button></article>)}</div> : <p className="secretary-empty">{searched ? 'Nenhum paciente encontrado.' : 'Busque por nome ou CPF para ver os cadastros.'}</p>}
      </section>
      <section aria-label="Ficha do paciente">
        {mode === 'edit' ? <PatientForm key={selected.cpf} initial={selected} editing busy={busy} error={error} onCancel={() => { setMode('view'); setError(''); }} onSave={save}/> : selected ? <PatientDetails patient={selected} onOpenChart={() => navigate(`/secretario/pacientes/${encodeURIComponent(selected.cpf)}/prontuario`)} onEdit={() => { setMode('edit'); setError(''); }} onInactivate={() => setConfirm('inativar')} onDelete={() => setConfirm('excluir')}/> : null}
      </section>
    </div>
    {mode === 'create' && <PatientCreateDialog busy={busy} error={error} onCancel={() => { setMode('view'); setError(''); }} onSave={save}/>}
    {confirm && <ConfirmDialog title={confirm === 'excluir' ? 'Excluir paciente?' : 'Inativar paciente?'} message={confirm === 'excluir' ? `A ficha de ${selected.nome} será removida. Esta ação não pode ser desfeita.` : `${selected.nome} deixará de ter um cadastro ativo.`} busy={busy} onCancel={() => setConfirm(null)} onConfirm={confirmAction}/>}
  </main>;
}
