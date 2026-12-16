package com.stravarengoefreitas.clinicaodontologica.domain.dentista.dto;

public record CadastrarDentistaRequest(String nome, String email, String senha, String cro, String especialidade) {}
