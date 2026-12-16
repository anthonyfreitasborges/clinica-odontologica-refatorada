package com.stravarengoefreitas.clinicaodontologica.domain.agendamento.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.StatusPagamento;
import java.math.BigDecimal;

public record AtualizarPagamentoRequest(StatusPagamento pagamento, BigDecimal valor) {}
