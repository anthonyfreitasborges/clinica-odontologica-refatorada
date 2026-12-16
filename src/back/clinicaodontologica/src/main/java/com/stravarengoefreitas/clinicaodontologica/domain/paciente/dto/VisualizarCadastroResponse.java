package com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.paciente.Paciente;
import java.time.LocalDate;



public record VisualizarCadastroResponse(
    String nomeCompleto,
    LocalDate dataNascimento,
    String sexo,
    String cpf,
    String rg,
    String estadoCivil,
    String profissao,
    String telefonePrincipal,
    String email,
    String preferenciaContato,
    String cep,
    String logradouro,
    String numeroEndereco,
    String complemento,
    String bairro,
    String cidade,
    String uf,
    String convenioPlano,
    String numeroCarteirinha,
    String alergiasConhecidas,
    String medicamentosEmUso,
    String observacoesClinicas
) {
    
    public VisualizarCadastroResponse(Paciente paciente) {
        this(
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
            paciente.getObservacoesClinicas()
        );
    }
}