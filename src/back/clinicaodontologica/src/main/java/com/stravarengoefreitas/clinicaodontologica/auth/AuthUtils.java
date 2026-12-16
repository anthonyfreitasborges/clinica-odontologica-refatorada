package com.stravarengoefreitas.clinicaodontologica.auth;

import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthUtils {

    private AuthUtils() {}

    public static Optional<UsuarioAutenticado> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado user) {
            return Optional.of(user);
        }

        return Optional.empty();
    }

    public static String dentistaIdLogado() {
        return currentUser()
                .filter(u -> u.getPerfil() == PerfilUsuario.DENTISTA)
                .map(UsuarioAutenticado::getId)
                .orElse(null);
    }

    public static String pacienteCpfLogado() {
        return currentUser()
                .filter(u -> u.getPerfil() == PerfilUsuario.PACIENTE)
                .map(UsuarioAutenticado::getId)
                .orElse(null);
    }
}