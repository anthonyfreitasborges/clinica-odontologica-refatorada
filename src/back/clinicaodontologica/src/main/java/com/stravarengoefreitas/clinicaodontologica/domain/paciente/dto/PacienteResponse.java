package com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import java.time.LocalDate;

public record PacienteResponse(
        String nome,
        @JsonFormat(pattern = "dd/MM/yyyy") // Define o formato de saída compatível com o frontend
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
        String obs_clinicas,
        boolean ativo
) {
    public static PacienteResponse fromEntity(Paciente paciente) {
        return new PacienteResponse(
                paciente.getNomeCompleto(),
                paciente.getDataNascimento(),
                paciente.getSexo(),
                paciente.getCpf(),
                paciente.getRg(),
                paciente.getEstadoCivil(),
                paciente.getProfissao(),
                paciente.getTelefonePrincipal(),
                paciente.getEmail(),
                paciente.getPreferenciaContato(),
                paciente.getCep(),
                paciente.getLogradouro(),
                paciente.getNumeroEndereco(),
                paciente.getComplemento(),
                paciente.getBairro(),
                paciente.getCidade(),
                paciente.getUf(),
                paciente.getConvenioPlano(),
                paciente.getNumeroCarteirinha(),
                paciente.getAlergiasConhecidas(),
                paciente.getMedicamentosEmUso(),
                paciente.getObservacoesClinicas(),
                paciente.isAtivo()
        );
    }
}
