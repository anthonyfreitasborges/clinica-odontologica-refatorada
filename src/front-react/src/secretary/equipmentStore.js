export function parseEquipmentPrice(value) {
  const cleaned = String(value).trim().replace(/\s/g, '');
  const normalized = cleaned.includes(',') || /^\d{1,3}(\.\d{3})+$/.test(cleaned)
    ? cleaned.replace(/\./g, '').replace(',', '.') : cleaned;
  return Number(normalized);
}

export function equipmentTotal(item) { return item.quantidade * item.valorUnitario; }
export function equipmentMonthlyCost(item) { return item.recorrente ? item.quantidadeMensal * item.valorUnitario : 0; }
