package com.stravarengoefreitas.clinicaodontologica.auth;

import com.stravarengoefreitas.clinicaodontologica.domain.dentista.DentistaRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.PacienteRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.secretario.SecretarioRepository;
import org.springframework.stereotype.Component;

/**
 * O login procura o e-mail nas três tabelas de usuários. Se o mesmo e-mail existir em dois perfis,
 * nenhum dos dois consegue entrar. Por isso todo cadastro e edição de e-mail passa por aqui.
 */
@Component
public class VerificadorDeEmail {

    private final PacienteRepository pacientes;
    private final DentistaRepository dentistas;
    private final SecretarioRepository secretarios;

    public VerificadorDeEmail(PacienteRepository pacientes, DentistaRepository dentistas,
            SecretarioRepository secretarios) {
        this.pacientes = pacientes;
        this.dentistas = dentistas;
        this.secretarios = secretarios;
    }

    public boolean emUso(String email) {
        return emUso(email, null);
    }

    /**
     * @param cpfDoPacienteEditado CPF do paciente que está sendo editado, para ele não conflitar
     *                             com o próprio e-mail. Use null em cadastros novos.
     */
    public boolean emUso(String email, String cpfDoPacienteEditado) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String valor = email.trim();
        boolean usadoPorPaciente = cpfDoPacienteEditado == null
                ? pacientes.existsByEmailIgnoreCase(valor)
                : pacientes.existsByEmailIgnoreCaseAndCpfNot(valor, cpfDoPacienteEditado);
        return usadoPorPaciente
                || dentistas.findByEmailIgnoreCase(valor).isPresent()
                || secretarios.findByEmailIgnoreCase(valor).isPresent();
    }
}
