import { useEffect, useRef, useState } from 'react';
import { api } from './api.js';
import AppointmentFlow from './AppointmentFlow.jsx';
import './assistant-dialog.css';

const greeting = { id: 1, author: 'assistant', text: 'Olá! Posso ajudar com informações da clínica ou iniciar um agendamento. Se você estiver com dor forte, inchaço importante, febre, sangramento persistente ou dificuldade para respirar ou engolir, procure atendimento odontológico ou médico urgente.' };

function Sparkle() {
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" aria-hidden="true"><path d="m12 2 2.4 7.6L22 12l-7.6 2.4L12 22l-2.4-7.6L2 12l7.6-2.4z"/></svg>;
}

function SendIcon() {
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M12 20V4m-6 6 6-6 6 6"/></svg>;
}

export default function AssistantDialog({ onClose }) {
  const [messages, setMessages] = useState([greeting]);
  const [draft, setDraft] = useState('');
  const [pending, setPending] = useState(false);
  const [error, setError] = useState('');
  const [booking, setBooking] = useState(false);
  const [attachment, setAttachment] = useState(null);
  const [imageType, setImageType] = useState('foto');
  const [suggestedServiceId, setSuggestedServiceId] = useState(null);
  const dialogRef = useRef(null);
  const inputRef = useRef(null);
  const listRef = useRef(null);

  useEffect(() => {
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    inputRef.current?.focus();
    function onKeyDown(event) {
      if (event.key === 'Escape') onClose();
      if (event.key !== 'Tab') return;
      const focusable = [...dialogRef.current.querySelectorAll('button:not(:disabled), textarea:not(:disabled), input:not(:disabled), select:not(:disabled)')];
      const first = focusable[0];
      const last = focusable.at(-1);
      if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
      else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
    }
    document.addEventListener('keydown', onKeyDown);
    return () => { document.body.style.overflow = previousOverflow; document.removeEventListener('keydown', onKeyDown); };
  }, [onClose]);

  useEffect(() => {
    listRef.current?.scrollTo({ top: listRef.current.scrollHeight });
  }, [messages, pending]);

  async function send(event) {
    event.preventDefault();
    const text = draft.trim();
    if ((!text && !attachment) || pending) return;
    const historico = messages.slice(1).slice(-8).map(item => ({ papel: item.author, texto: item.text }));
    const file = attachment;
    const userMessage = { id: crypto.randomUUID(), author: 'user', text: file ? `${text ? `${text}\n` : ''}[${imageType === 'radiografia' ? 'Radiografia' : 'Foto da boca'} enviada]` : text };
    setMessages(current => [...current, userMessage]);
    setDraft('');
    setPending(true);
    setError('');
    try {
      let result;
      if (file) {
        const form = new FormData();
        form.append('imagem', file);
        form.append('tipo', imageType);
        form.append('mensagem', text);
        result = await api.assistenteEnviarImagem(form);
        setSuggestedServiceId(result.servicoId);
        setAttachment(null);
      } else {
        result = await api.assistenteEnviar({ mensagem: text, historico });
        setSuggestedServiceId(null);
      }
      setMessages(current => [...current, { id: crypto.randomUUID(), author: 'assistant', text: result.resposta }]);
      if (result.iniciarAgendamento) setBooking(true);
    } catch (requestError) {
      setMessages(current => current.filter(item => item.id !== userMessage.id));
      setDraft(text);
      setAttachment(file);
      setError(requestError.status === 503 ? 'O assistente ainda não foi configurado no servidor.'
        : requestError.status === 429 ? 'Limite de mensagens atingido. Aguarde um minuto.'
          : requestError.status === 400 || requestError.status === 413 ? 'Imagem inválida. Escolha um JPEG ou PNG de até 5 MB.'
          : 'Não foi possível obter uma resposta. Tente novamente.');
    } finally {
      setPending(false);
      inputRef.current?.focus();
    }
  }

  return <div className="assistant-overlay" onMouseDown={event => { if (event.target === event.currentTarget) onClose(); }}>
    <section ref={dialogRef} className={`assistant-dialog${booking ? ' assistant-dialog--booking' : ''}`} role="dialog" aria-modal="true" aria-labelledby="assistant-dialog-title" aria-describedby={booking ? undefined : 'assistant-disclaimer'}>
      <header className="assistant-dialog__header">
        <div><h2 id="assistant-dialog-title">{booking ? 'Agendar consulta' : 'Assistente de saúde bucal'}</h2><p>{booking ? 'Mesmo fluxo da agenda do paciente' : 'Conversa com inteligência artificial'}</p></div>
        <button type="button" className="assistant-dialog__close" onClick={onClose} aria-label="Fechar">×</button>
      </header>
      {booking ? <div className="assistant-dialog__booking"><AppointmentFlow embedded initialServiceId={suggestedServiceId} onCancel={() => setBooking(false)} onComplete={onClose}/></div> : <>
      <p id="assistant-disclaimer" className="assistant-dialog__disclaimer">Fotos ajudam a orientar a escolha inicial do serviço. Radiografias e casos duvidosos precisam de avaliação por dentista; o chat não fornece diagnóstico.</p>
      <div ref={listRef} className="assistant-dialog__messages" role="log" aria-label="Mensagens da conversa" aria-live="polite">
        <div className="assistant-dialog__date">Conversa atual · Hoje</div>
        {messages.map(message => <div key={message.id} className={`assistant-message assistant-message--${message.author}`}>
          {message.author === 'assistant' && <span className="assistant-message__symbol"><Sparkle/></span>}
          <div className="assistant-message__content"><span className="assistant-message__author">{message.author === 'assistant' ? 'Assistente' : 'Você'}</span><p>{message.text}</p></div>
        </div>)}
        {pending && <p className="assistant-dialog__waiting" role="status">Assistente respondendo...</p>}
      </div>
      <form className="assistant-dialog__composer" onSubmit={send}>
        <label htmlFor="assistant-text">Sua mensagem</label>
        <textarea ref={inputRef} id="assistant-text" maxLength="1200" disabled={pending} value={draft} onChange={event => setDraft(event.target.value)} onKeyDown={event => { if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); event.currentTarget.form.requestSubmit(); } }} placeholder="Descreva sua dúvida ou sintomas..." rows="2"/>
        {attachment && <div className="assistant-dialog__attachment"><span>{attachment.name}</span><button type="button" onClick={() => setAttachment(null)} aria-label="Remover imagem">×</button></div>}
        {attachment && <label className="assistant-dialog__image-type">Tipo de imagem <select value={imageType} onChange={event => setImageType(event.target.value)} disabled={pending}><option value="foto">Foto da boca</option><option value="radiografia">Radiografia odontológica</option></select></label>}
        <div className="assistant-dialog__controls">
          <label className="assistant-dialog__attach">Adicionar imagem <input type="file" accept="image/jpeg,image/png" disabled={pending} onChange={event => { const file = event.target.files?.[0]; if (file) { if (!['image/jpeg', 'image/png'].includes(file.type) || file.size > 5_000_000) setError('Escolha um JPEG ou PNG de até 5 MB.'); else { setAttachment(file); setError(''); } } event.target.value = ''; }}/></label>
          <button type="submit" className="assistant-dialog__send" disabled={(!draft.trim() && !attachment) || pending} aria-label="Enviar mensagem"><SendIcon/></button>
        </div>
        {error && <p className="assistant-dialog__error" role="alert">{error}</p>}
        <p className="assistant-dialog__note">Fotos da boca e a descrição são enviadas ao Azure AI Foundry para análise inicial. Radiografias são encaminhadas para avaliação sem análise pela IA. A imagem não é salva pelo chat. Evite incluir nome, CPF ou outros dados pessoais na imagem.</p>
      </form>
      <button type="button" className="assistant-dialog__book" onClick={() => setBooking(true)}>{suggestedServiceId ? 'Agendar serviço sugerido' : 'Agendar consulta'}</button>
      </>}
    </section>
  </div>;
}
