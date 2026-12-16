package com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto;

import java.time.LocalDate;

public record AtualizarPacienteRequest(
        String nome,
        LocalDate nascimento_iso,
        String sexo,
        String cpf,
        String rg,
        String estado_civil,
        String profissao,
        String tel_principal,
        String email,
        String pref_contato,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        String convenio,
        String carteirinha,
        String alergias,
        String medicamentos,
        String obs_clinicas
) {
}
