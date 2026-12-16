package com.stravarengoefreitas.clinicaodontologica.auth.dto;

public record LoginResponse(String token, String perfil, String id, String nome, String email) {}
