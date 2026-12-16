package com.stravarengoefreitas.clinicaodontologica.domain.secretario.dto;

import com.stravarengoefreitas.clinicaodontologica.domain.secretario.Secretario;

public record SecretarioResponse(
        Long id,
        String nome,
        String email
) {

    public static SecretarioResponse fromEntity(Secretario secretario) {
        return new SecretarioResponse(
                secretario.getId(),
                secretario.getNome(),
                secretario.getEmail()
        );
    }
}
