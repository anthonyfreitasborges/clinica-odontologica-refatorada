## 5. Indicadores de desempenho

Nessa seção estão os indicadores de desempenho da aplicação da clinica odontológica

| **Indicador** | **Objetivos** | **Descrição** | **Fonte de dados** | **Fórmula de cálculo** |
| ---           | ---           | ---           | ---             | ---             |
| Serviços mais solicitados | Medir o mais utilizado para que o estoque acompanhe | Ranking de serviços mais solicitados | Tabela agendamentos | (número de agendamentos de um serviço / número total de agendamentos) * 100 |
| Pacientes com risco clínico | suporte a segurança clínica e triagem | Medir a porcentagem de pacientes que tem alergias ou fazem uso de medicamentos | Tabela pacientes | (pacientes com alergia ou medicamento registrado / total de pacientes) * 100 |
| Receita potencial | aproximar a receita esperada antes de cancelamentos | calcula a receita potencial esperada | Tabela agendamentos (coluna valor_cobrado) | soma do valor cobrado nas consultas que não foram canceladas nem recusadas, agrupada por serviço |

O valor cobrado é gravado na consulta no momento do agendamento (e pode ser ajustado pela secretaria no pagamento). Assim, mudar o preço de um serviço não altera a receita de consultas que já existem. Os indicadores de serviços e receita são calculados na tela de relatório da secretaria a partir das consultas, e o de risco clínico vem do endpoint `/api/indicadores/risco-clinico`.
