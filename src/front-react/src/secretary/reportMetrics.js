const excludedStatuses = new Set(['CANCELADO', 'REJEITADO']);

export function appointmentReport(appointments, services, period) {
  const included = appointments.filter(item => item.dia && item.servico && !excludedStatuses.has(item.status)
    && (period === 'todos' || item.dia.slice(0, 7) === period));
  const grouped = new Map();
  let revenueCents = 0;
  let unpriced = 0;

  for (const appointment of included) {
    const name = appointment.servico.trim();
    const key = name.toLocaleLowerCase('pt-BR');
    const row = grouped.get(key) || { name, count: 0, revenueCents: 0, unpriced: 0 };
    row.count += 1;
    const recorded = appointment.valor;
    const price = recorded !== null && recorded !== undefined && recorded !== ''
      ? Number(recorded) : NaN;
    if (Number.isFinite(price) && price >= 0) {
      const cents = Math.round(price * 100);
      row.revenueCents += cents;
      revenueCents += cents;
    } else {
      row.unpriced += 1;
      unpriced += 1;
    }
    grouped.set(key, row);
  }

  return {
    count: included.length,
    revenue: revenueCents / 100,
    unpriced,
    rows: [...grouped.values()].map(row => ({
      name: row.name, count: row.count, share: row.count * 100 / included.length,
      revenue: row.revenueCents / 100, unpriced: row.unpriced,
    })).sort((a, b) => b.count - a.count || a.name.localeCompare(b.name, 'pt-BR')),
  };
}

export function equipmentReport(items) {
  const totalCents = items.reduce((sum, item) => sum + Math.round(Number(item.quantidade) * Number(item.valorUnitario) * 100), 0);
  const monthlyCents = items.reduce((sum, item) => sum + (item.recorrente
    ? Math.round(Number(item.quantidadeMensal) * Number(item.valorUnitario) * 100) : 0), 0);
  return { count: items.length, total: totalCents / 100, monthly: monthlyCents / 100 };
}
