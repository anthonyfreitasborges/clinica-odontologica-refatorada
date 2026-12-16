import test from 'node:test';
import assert from 'node:assert/strict';
import { appointmentReport, equipmentReport } from '../src/secretary/reportMetrics.js';

test('contagem, participação e receita usam as mesmas consultas válidas do período', () => {
  const services = [
    { nome: 'Consulta odontológica', preco: 120 },
    { nome: 'Limpeza', preco: 180 },
    { nome: 'Clareamento', preco: 650 },
  ];
  const appointments = [
    ...Array.from({ length: 4 }, () => ({ dia: '2026-11-18', servico: 'Consulta odontológica', valor: 120, status: 'APROVADO' })),
    { dia: '2026-11-19', servico: 'Limpeza', valor: 180, status: 'PENDENTE' },
    { dia: '2026-11-20', servico: 'Clareamento', valor: 650, status: 'REALIZADA' },
    { dia: '2026-11-21', servico: 'Clareamento', status: 'CANCELADO' },
    { dia: '2026-11-22', servico: 'Limpeza', status: 'REJEITADO' },
    { dia: '2026-10-18', servico: 'Consulta odontológica', status: 'APROVADO' },
  ];

  const report = appointmentReport(appointments, services, '2026-11');

  assert.equal(report.count, 6);
  assert.equal(report.revenue, 1310);
  assert.equal(report.rows[0].count, 4);
  assert.equal(report.rows[0].revenue, 480);
  assert.equal(report.rows[0].share.toFixed(1), '66.7');
  assert.equal(report.rows.reduce((sum, row) => sum + row.revenue, 0), report.revenue);
});

test('valor registrado prevalece e ausência de preço não vira zero conhecido', () => {
  const report = appointmentReport([
    { dia: '2026-11-18', servico: 'Limpeza', valor: 150, status: 'APROVADO' },
    { dia: '2026-11-18', servico: 'Serviço antigo', status: 'APROVADO' },
  ], [{ nome: 'Limpeza', preco: 180 }], '2026-11');

  assert.equal(report.revenue, 150);
  assert.equal(report.unpriced, 1);
  assert.equal(report.rows.find(row => row.name === 'Serviço antigo').unpriced, 1);
});

test('inventário e previsão mensal usam quantidade e preço unitário', () => {
  const report = equipmentReport([
    { quantidade: 2, valorUnitario: 8000, recorrente: false },
    { quantidade: 1, valorUnitario: 6500, recorrente: false },
    { quantidade: 5, valorUnitario: 50, recorrente: true, quantidadeMensal: 5 },
    { quantidade: 10, valorUnitario: 10, recorrente: true, quantidadeMensal: 10 },
  ]);

  assert.deepEqual(report, { count: 4, total: 22850, monthly: 350 });
});
