export function PageHeader({ title, description, action }) {
  return <header className="secretary-page__heading"><div><h1>{title}</h1><p>{description}</p></div>{action}</header>;
}

export function ConfirmDialog({ title, message, busy, onCancel, onConfirm }) {
  return <div className="secretary-overlay" onMouseDown={event => { if (event.target === event.currentTarget && !busy) onCancel(); }}>
    <section role="alertdialog" aria-modal="true" aria-labelledby="secretary-confirm-title" aria-describedby="secretary-confirm-message" className="secretary-dialog">
      <h2 id="secretary-confirm-title">{title}</h2><p id="secretary-confirm-message">{message}</p>
      <div className="secretary-dialog__actions"><button type="button" className="secretary-button--secondary" disabled={busy} onClick={onCancel}>Voltar</button><button type="button" className="secretary-button--danger" disabled={busy} onClick={onConfirm}>{busy ? 'Aguarde...' : 'Confirmar'}</button></div>
    </section>
  </div>;
}

export const money = value => Number(value || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
export const dateLabel = iso => iso ? iso.split('-').reverse().join('/') : 'Data não informada';
