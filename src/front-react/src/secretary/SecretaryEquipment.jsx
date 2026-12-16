import { useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api.js';
import { ConfirmDialog, PageHeader, money } from './SecretaryCommon.jsx';
import { equipmentMonthlyCost, equipmentTotal, parseEquipmentPrice } from './equipmentStore.js';
import './equipment.css';

function EquipmentDialog({ initial, saveError, onClose, onSave }) {
  const dialogRef = useRef(null);
  const [form, setForm] = useState({
    nome: initial?.nome || '', quantidade: String(initial?.quantidade ?? ''),
    valorUnitario: initial ? initial.valorUnitario.toFixed(2).replace('.', ',') : '',
    recorrente: initial?.recorrente || false, quantidadeMensal: String(initial?.quantidadeMensal ?? ''),
    diaCompra: String(initial?.diaCompra ?? ''),
  });
  const [error, setError] = useState('');
  const price = parseEquipmentPrice(form.valorUnitario);
  const quantity = Number(form.quantidade);
  const monthlyQuantity = Number(form.quantidadeMensal);
  const total = Number.isFinite(price) && quantity > 0 ? price * quantity : 0;
  const monthlyCost = form.recorrente && Number.isFinite(price) && monthlyQuantity > 0 ? price * monthlyQuantity : 0;

  useEffect(() => {
    const oldOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const onKeyDown = event => {
      if (event.key === 'Escape') onClose();
      if (event.key !== 'Tab') return;
      const elements = [...dialogRef.current.querySelectorAll('button:not(:disabled), input:not(:disabled)')];
      if (event.shiftKey && document.activeElement === elements[0]) { event.preventDefault(); elements.at(-1)?.focus(); }
      else if (!event.shiftKey && document.activeElement === elements.at(-1)) { event.preventDefault(); elements[0]?.focus(); }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => { document.body.style.overflow = oldOverflow; document.removeEventListener('keydown', onKeyDown); };
  }, [onClose]);

  function update(key, value) { setForm(current => ({ ...current, [key]: value })); }
  function submit(event) {
    event.preventDefault();
    const day = Number(form.diaCompra);
    if (!form.nome.trim() || !Number.isInteger(quantity) || quantity < 1 || !Number.isFinite(price) || price <= 0) {
      setError('Informe nome, quantidade e valor unitário válidos.'); return;
    }
    if (form.recorrente && (!Number.isInteger(monthlyQuantity) || monthlyQuantity < 1 || !Number.isInteger(day) || day < 1 || day > 28)) {
      setError('Para a compra mensal, informe uma quantidade e um dia entre 1 e 28.'); return;
    }
    setError('');
    onSave({ id: initial?.id, nome: form.nome.trim(), quantidade: quantity,
      valorUnitario: price, recorrente: form.recorrente,
      quantidadeMensal: form.recorrente ? monthlyQuantity : null, diaCompra: form.recorrente ? day : null });
  }

  return <div className="secretary-overlay" onMouseDown={event => { if (event.target === event.currentTarget) onClose(); }}>
    <section ref={dialogRef} className="equipment-dialog" role="dialog" aria-modal="true" aria-labelledby="equipment-dialog-title" aria-describedby="equipment-dialog-description">
      <header className="equipment-dialog__header"><div><h2 id="equipment-dialog-title">{initial ? 'Editar equipamento' : 'Adicionar equipamento'}</h2><p id="equipment-dialog-description">Informe os dados do equipamento.</p></div><button type="button" aria-label="Fechar" className="equipment-dialog__close" onClick={onClose}>×</button></header>
      <form onSubmit={submit}>
        <div className="equipment-form-grid">
          <label className="secretary-field secretary-field--full"><span>Nome do equipamento <b aria-hidden="true">*</b></span><input autoFocus required maxLength="150" placeholder="Ex.: Kit de brocas" value={form.nome} onChange={event => update('nome', event.target.value)}/></label>
          <label className="secretary-field"><span>Quantidade <b aria-hidden="true">*</b></span><input required type="number" min="1" step="1" value={form.quantidade} onChange={event => update('quantidade', event.target.value)}/></label>
          <label className="secretary-field"><span>Valor unitário (R$) <b aria-hidden="true">*</b></span><input required inputMode="decimal" placeholder="50,00" value={form.valorUnitario} onChange={event => update('valorUnitario', event.target.value)}/></label>
          <div className="secretary-field secretary-field--full"><span>Valor total</span><output className="equipment-total">{money(total)}</output></div>
        </div>
        <div className="equipment-recurring"><button type="button" role="switch" aria-checked={form.recorrente} aria-label="Compra mensal recorrente" className={`equipment-switch${form.recorrente ? ' is-on' : ''}`} onClick={() => update('recorrente', !form.recorrente)}><span/></button><div><strong>Compra mensal recorrente</strong><small>Planeje a reposição deste item todos os meses.</small></div></div>
        {form.recorrente && <><div className="equipment-form-grid">
          <label className="secretary-field"><span>Quantidade por mês <b aria-hidden="true">*</b></span><input required type="number" min="1" step="1" value={form.quantidadeMensal} onChange={event => update('quantidadeMensal', event.target.value)}/></label>
          <label className="secretary-field"><span>Dia da compra <b aria-hidden="true">*</b></span><input required type="number" min="1" max="28" step="1" value={form.diaCompra} onChange={event => update('diaCompra', event.target.value)}/></label>
        </div><div className="equipment-forecast"><span>Custo mensal previsto</span><strong>{money(monthlyCost)}</strong><small>{monthlyQuantity || 0} × {money(price || 0)} por mês</small></div></>}
        {(error || saveError) && <p role="alert" className="secretary-error">{error || saveError}</p>}
        <div className="equipment-dialog__actions"><button type="button" className="secretary-button--secondary" onClick={onClose}>Cancelar</button><button type="submit" className="secretary-button">Salvar equipamento</button></div>
        <p className="equipment-dialog__note">A recorrência registra uma previsão de compra. Não executa compras ou pagamentos automaticamente.</p>
      </form>
    </section>
  </div>;
}

export default function SecretaryEquipment() {
  const [items, setItems] = useState([]);
  const [query, setQuery] = useState('');
  const [filter, setFilter] = useState('todas');
  const [editing, setEditing] = useState(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [deleting, setDeleting] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    api.secretariaEquipamentos().then(data => { if (active) setItems(data); })
      .catch(() => { if (active) setError('Não foi possível carregar o inventário.'); });
    return () => { active = false; };
  }, []);

  const visible = useMemo(() => items.filter(item => item.nome.toLocaleLowerCase('pt-BR').includes(query.trim().toLocaleLowerCase('pt-BR'))
    && (filter === 'todas' || (filter === 'mensais' ? item.recorrente : !item.recorrente))), [items, query, filter]);
  const total = items.reduce((sum, item) => sum + equipmentTotal(item), 0);
  const monthly = items.reduce((sum, item) => sum + equipmentMonthlyCost(item), 0);

  async function save(item) {
    try {
      const saved = await api.secretariaSalvarEquipamento(item);
      setItems(current => editing ? current.map(entry => entry.id === saved.id ? saved : entry) : [...current, saved]);
      setError(''); setSuccess(editing ? 'Equipamento atualizado.' : 'Equipamento cadastrado.');
      setDialogOpen(false); setEditing(null);
    } catch { setError('Não foi possível salvar o equipamento no servidor.'); }
  }
  async function remove() {
    try { await api.secretariaExcluirEquipamento(deleting.id); }
    catch { setError('Não foi possível excluir o equipamento.'); setDeleting(null); return; }
    const next = items.filter(item => item.id !== deleting.id);
    setItems(next); setSuccess('Equipamento excluído.'); setError('');
    setDeleting(null);
  }
  function closeDialog() { setDialogOpen(false); setEditing(null); }

  return <main className="secretary-page equipment-page">
    <PageHeader title="Equipamentos" description="Gerencie quantidades, valores e compras recorrentes." action={<button type="button" className="secretary-button" onClick={() => { setEditing(null); setDialogOpen(true); setError(''); setSuccess(''); }}><span aria-hidden="true">＋</span>Adicionar equipamento</button>}/>
    {error && <p role="alert" className="secretary-error">{error}</p>}
    {success && <p role="status" className="secretary-success">{success}</p>}
    <div className="secretary-grid equipment-stats">
      <div className="secretary-panel secretary-stat"><span>Itens cadastrados</span><strong>{items.length}</strong></div>
      <div className="secretary-panel secretary-stat"><span>Valor total</span><strong>{money(total)}</strong></div>
      <div className="secretary-panel secretary-stat"><span>Previsão mensal</span><strong>{money(monthly)}</strong></div>
    </div>
    <div className="equipment-filters">
      <label className="equipment-search"><span className="sr-only">Buscar equipamento</span><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="10.5" cy="10.5" r="7"/><path d="m16 16 5 5"/></svg><input placeholder="Buscar equipamento" value={query} onChange={event => setQuery(event.target.value)}/></label>
      <label className="secretary-field"><span className="sr-only">Tipo de compra</span><select aria-label="Tipo de compra" value={filter} onChange={event => setFilter(event.target.value)}><option value="todas">Todas as compras</option><option value="mensais">Compras mensais</option><option value="pontuais">Compras pontuais</option></select></label>
    </div>
    {visible.length ? <>
      <div className="secretary-table-wrap secretary-desktop-table"><table className="secretary-table equipment-table"><thead><tr><th>Equipamento</th><th>Quantidade</th><th>Valor unitário</th><th>Total</th><th>Compra</th><th>Ações</th></tr></thead><tbody>{visible.map(item => <tr key={item.id}><td><strong>{item.nome}</strong></td><td>{item.quantidade}</td><td>{money(item.valorUnitario)}</td><td>{money(equipmentTotal(item))}</td><td><span className={`equipment-badge${item.recorrente ? ' is-monthly' : ''}`}>{item.recorrente ? 'Mensal' : 'Pontual'}</span></td><td><div className="equipment-actions"><button type="button" className="secretary-button--secondary" aria-label={`Editar ${item.nome}`} onClick={() => { setEditing(item); setDialogOpen(true); setError(''); setSuccess(''); }}>Editar</button><button type="button" className="secretary-button--secondary" aria-label={`Excluir ${item.nome}`} onClick={() => setDeleting(item)}>Excluir</button></div></td></tr>)}</tbody></table></div>
      <div className="secretary-mobile-list equipment-mobile-list">{visible.map(item => <article className="secretary-panel" key={item.id}><div className="equipment-mobile-list__heading"><strong>{item.nome}</strong><span className={`equipment-badge${item.recorrente ? ' is-monthly' : ''}`}>{item.recorrente ? 'Mensal' : 'Pontual'}</span></div><span>{item.quantidade} × {money(item.valorUnitario)}</span><strong>Total: {money(equipmentTotal(item))}</strong>{item.recorrente && <span>Previsão mensal: {money(equipmentMonthlyCost(item))}</span>}<div className="equipment-actions"><button type="button" className="secretary-button--secondary" aria-label={`Editar ${item.nome}`} onClick={() => { setEditing(item); setDialogOpen(true); setError(''); setSuccess(''); }}>Editar</button><button type="button" className="secretary-button--secondary" aria-label={`Excluir ${item.nome}`} onClick={() => setDeleting(item)}>Excluir</button></div></article>)}</div>
    </> : <p className="secretary-empty">{items.length ? 'Nenhum equipamento corresponde aos filtros.' : 'Nenhum equipamento cadastrado. Use “Adicionar equipamento” para começar.'}</p>}
    {dialogOpen && <EquipmentDialog initial={editing} saveError={error} onClose={closeDialog} onSave={save}/>}
    {deleting && <ConfirmDialog title="Excluir equipamento?" message={`O equipamento ${deleting.nome} será removido. Esta ação não pode ser desfeita.`} onCancel={() => setDeleting(null)} onConfirm={remove}/>}
  </main>;
}
