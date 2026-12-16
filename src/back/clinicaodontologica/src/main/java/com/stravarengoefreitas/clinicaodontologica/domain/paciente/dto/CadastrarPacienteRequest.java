package com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto;

import com.fasterxml.jackson.annotation.JsonFormat; // Importação necessária
import java.time.LocalDate;

public record CadastrarPacienteRequest(
        String nome,
        
       @JsonFormat(pattern = "dd/MM/yyyy") 
        LocalDate nascimento_iso, 
        String sexo,
        String cpf,
        String rg,
        String estado_civil,
        String profissao,
        String tel_principal,
        String email,
        String senha,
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
