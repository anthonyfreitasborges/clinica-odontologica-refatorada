import { useEffect, useMemo, useState } from 'react';

const weekdays = ['DOM', 'SEG', 'TER', 'QUA', 'QUI', 'SEX', 'SÁB'];
const monthTitle = date => {
  const title = date.toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' });
  return title.charAt(0).toUpperCase() + title.slice(1);
};
const dateKey = date => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;

export default function BookingCalendar({ availableDates, selectedDate, onSelect }) {
  const [month, setMonth] = useState(() => {
    const first = selectedDate ? new Date(`${selectedDate}T12:00:00`) : new Date();
    return new Date(first.getFullYear(), first.getMonth(), 1);
  });

  useEffect(() => {
    if (!selectedDate) return;
    const chosen = new Date(`${selectedDate}T12:00:00`);
    setMonth(current => current.getMonth() === chosen.getMonth() && current.getFullYear() === chosen.getFullYear()
      ? current : new Date(chosen.getFullYear(), chosen.getMonth(), 1));
  }, [selectedDate]);

  const available = useMemo(() => new Set(availableDates), [availableDates]);
  const cells = useMemo(() => {
    const startOffset = new Date(month.getFullYear(), month.getMonth(), 1).getDay();
    const lastDay = new Date(month.getFullYear(), month.getMonth() + 1, 0).getDate();
    return [...Array(startOffset).fill(null), ...Array.from({ length: lastDay }, (_, index) => index + 1)];
  }, [month]);
  const today = dateKey(new Date());

  function moveMonth(delta) {
    const next = new Date(month.getFullYear(), month.getMonth() + delta, 1);
    const prefix = dateKey(next).slice(0, 7);
    const firstAvailable = availableDates.filter(date => date.startsWith(prefix)).sort()[0] || null;
    setMonth(next);
    onSelect(firstAvailable);
  }

  return <div className="booking-calendar">
    <div className="booking-calendar__head">
      <button type="button" onClick={() => moveMonth(-1)} aria-label="Mês anterior">‹</button>
      <h3>{monthTitle(month)}</h3>
      <button type="button" onClick={() => moveMonth(1)} aria-label="Próximo mês">›</button>
    </div>
    <div className={`booking-calendar__grid${cells.length > 35 ? ' is-six-weeks' : ''}`} role="grid" aria-label={`Calendário de ${monthTitle(month)}`}>
      {weekdays.map(day => <span className="booking-calendar__weekday" key={day}>{day}</span>)}
      {cells.map((day, index) => {
        if (!day) return <span key={`empty-${index}`} aria-hidden="true"/>;
        const key = dateKey(new Date(month.getFullYear(), month.getMonth(), day));
        const enabled = key >= today && available.has(key);
        return <button type="button" key={key} className={`booking-calendar__day${enabled ? ' is-available' : ''}${key === selectedDate ? ' is-selected' : ''}`}
          disabled={!enabled} aria-label={`${day} de ${monthTitle(month)}${enabled ? ', horários disponíveis' : ', indisponível'}`}
          aria-pressed={key === selectedDate} onClick={() => onSelect(key)}>{day}</button>;
      })}
    </div>
    <div className="booking-calendar__legend"><span><i/> Com horários disponíveis</span><span><i/> Indisponível</span></div>
  </div>;
}
