package com.stravarengoefreitas.clinicaodontologica.domain.paciente;

import com.stravarengoefreitas.clinicaodontologica.auth.VerificadorDeEmail;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto.AtualizarPacienteRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto.CadastrarPacienteRequest;
import com.stravarengoefreitas.clinicaodontologica.domain.paciente.dto.PacienteResponse;
import com.stravarengoefreitas.clinicaodontologica.domain.agendamento.AgendamentoRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.clinica.ClinicalRecordRepository;
import com.stravarengoefreitas.clinicaodontologica.domain.clinica.TreatmentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    @PersistenceContext
    private EntityManager entityManager;

    private final PasswordEncoder passwordEncoder;
    private final AgendamentoRepository agendamentoRepository;
    private final ClinicalRecordRepository clinicalRecordRepository;
    private final TreatmentRepository treatmentRepository;
    private final VerificadorDeEmail verificadorDeEmail;

    public PacienteController(PasswordEncoder passwordEncoder, AgendamentoRepository agendamentoRepository,
                              ClinicalRecordRepository clinicalRecordRepository, TreatmentRepository treatmentRepository,
                              VerificadorDeEmail verificadorDeEmail) {
        this.passwordEncoder = passwordEncoder;
        this.agendamentoRepository = agendamentoRepository;
        this.clinicalRecordRepository = clinicalRecordRepository;
        this.treatmentRepository = treatmentRepository;
        this.verificadorDeEmail = verificadorDeEmail;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<PacienteResponse> cadastrarPaciente(@RequestBody CadastrarPacienteRequest request) {
        if (isBlank(request.nome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o nome do paciente.");
        }
        if (!CpfValidator.isValid(request.cpf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido.");
        }
        if (request.senha() != null && !request.senha().isBlank() && request.senha().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve ter ao menos 8 caracteres.");
        }
        if (verificadorDeEmail.emUso(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        // O CPF é a chave primária. Novos cadastros são gravados só com dígitos.
        String cpfNormalizado = CpfValidator.normalize(request.cpf());
        if (buscarPacientePorCpf(cpfNormalizado) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado.");
        }

        Paciente paciente = new Paciente();
        preencherDados(paciente, request.nome().trim(), request.nascimento_iso(), request.sexo(), cpfNormalizado,
                       request.rg(), request.estado_civil(), request.profissao(), request.tel_principal(),
                       trimToNull(request.email()), request.pref_contato(), request.cep(), request.logradouro(),
                       request.numero(), request.complemento(), request.bairro(), request.cidade(),
                       request.uf(), request.convenio(), request.carteirinha(), request.alergias(),
                       request.medicamentos(), request.obs_clinicas());

        if (!isBlank(request.senha())) {
            paciente.setSenha(passwordEncoder.encode(request.senha()));
        }

        entityManager.persist(paciente);
        return ResponseEntity.ok(PacienteResponse.fromEntity(paciente));
    }

    @GetMapping("/{cpf}")
    public ResponseEntity<PacienteResponse> buscarPorCpf(@PathVariable("cpf") String cpf) {
        return ResponseEntity.ok(PacienteResponse.fromEntity(buscarOuFalhar(cpf)));
    }

    @GetMapping
    public ResponseEntity<List<PacienteResponse>> buscarPacientes(
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "cpf", required = false) String cpf
    ) {
        if (!isBlank(cpf)) {
            Paciente paciente = buscarPacientePorCpf(cpf);
            if (paciente == null) {
                return ResponseEntity.ok(List.of());
            }
            return ResponseEntity.ok(List.of(PacienteResponse.fromEntity(paciente)));
        }

        String nomeBusca = nome == null ? "" : nome.trim().toLowerCase();
        if (nomeBusca.length() < 2) {
            return ResponseEntity.ok(List.of());
        }

        TypedQuery<Paciente> query = entityManager.createQuery(
                "SELECT p FROM Paciente p WHERE LOWER(p.nomeCompleto) LIKE :nome ORDER BY p.nomeCompleto",
                Paciente.class
        );
        query.setParameter("nome", "%" + nomeBusca + "%");
        query.setMaxResults(20);

        List<PacienteResponse> resultado = query.getResultList()
                .stream()
                .map(PacienteResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(resultado);
    }

    /**
     * Atualiza os dados usando o CPF da URL. O CPF em si não pode ser alterado por aqui.
     */
    @Transactional
    @PutMapping("/{cpf}")
    public ResponseEntity<PacienteResponse> atualizarPaciente(@PathVariable("cpf") String cpf, @RequestBody AtualizarPacienteRequest request) {
        Paciente paciente = buscarOuFalhar(cpf);

        if (isBlank(request.nome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o nome do paciente.");
        }
        if (verificadorDeEmail.emUso(request.email(), paciente.getCpf())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        // Usa o CPF que está gravado (pode estar com ou sem máscara), e não o da URL,
        // para não tentar trocar a chave primária da entidade.
        preencherDados(paciente, request.nome().trim(), request.nascimento_iso(), request.sexo(), paciente.getCpf(),
                       request.rg(), request.estado_civil(), request.profissao(), request.tel_principal(),
                       trimToNull(request.email()), request.pref_contato(), request.cep(),
                       request.logradouro(), request.numero(), request.complemento(), request.bairro(),
                       request.cidade(), request.uf(), request.convenio(), request.carteirinha(),
                       request.alergias(), request.medicamentos(), request.obs_clinicas());

        Paciente pacienteAtualizado = entityManager.merge(paciente);
        return ResponseEntity.ok(PacienteResponse.fromEntity(pacienteAtualizado));
    }

    @Transactional
    @DeleteMapping("/{cpf}")
    public ResponseEntity<Void> excluirPaciente(@PathVariable("cpf") String cpf) {
        Paciente paciente = buscarOuFalhar(cpf);
        // As verificações usam o CPF gravado no banco, que pode ter formato diferente do CPF da URL.
        String cpfGravado = paciente.getCpf();
        if (agendamentoRepository.existsByPaciente_Cpf(cpfGravado)
                || clinicalRecordRepository.existsByPaciente_Cpf(cpfGravado)
                || treatmentRepository.existsByPaciente_Cpf(cpfGravado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Paciente com consultas ou histórico clínico não pode ser excluído. Use a inativação.");
        }
        entityManager.remove(paciente);
        return ResponseEntity.noContent().build();
    }

    @Transactional
    @PatchMapping("/{cpf}/inativar")
    public ResponseEntity<Void> inativarPaciente(@PathVariable("cpf") String cpf) {
        Paciente paciente = buscarOuFalhar(cpf);
        paciente.setAtivo(false);
        entityManager.merge(paciente);
        return ResponseEntity.noContent().build();
    }

    private Paciente buscarOuFalhar(String cpf) {
        Paciente paciente = buscarPacientePorCpf(cpf);
        if (paciente == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado.");
        }
        return paciente;
    }

    // Aceita CPF com ou sem máscara, porque o banco tem registros antigos nos dois formatos.
    private Paciente buscarPacientePorCpf(String cpfParam) {
        if (isBlank(cpfParam)) {
            return null;
        }

        String cpfInformado = cpfParam.trim();
        Paciente paciente = entityManager.find(Paciente.class, cpfInformado);
        if (paciente != null) {
            return paciente;
        }

        String cpfDigitos = cpfInformado.replaceAll("\\D", "");
        if (cpfDigitos.length() != 11) {
            return null;
        }

        String cpfMascarado = cpfDigitos.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        if (!cpfMascarado.equals(cpfInformado)) {
            paciente = entityManager.find(Paciente.class, cpfMascarado);
            if (paciente != null) {
                return paciente;
            }
        }

        if (!cpfDigitos.equals(cpfInformado)) {
            paciente = entityManager.find(Paciente.class, cpfDigitos);
            if (paciente != null) {
                return paciente;
            }
        }

        return null;
    }

    // Método auxiliar para evitar repetição de código
    private void preencherDados(Paciente p, String nome, java.time.LocalDate nasc, String sexo, String cpf,
                                String rg, String civil, String prof, String tel1, String email,
                                String pref, String cep, String log, String num, String comp, String bairro,
                                String cid, String uf, String conv, String cart, String alerg, String meds, String obs) {
        p.setNomeCompleto(nome);
        p.setDataNascimento(nasc);
        p.setSexo(sexo);
        p.setCpf(cpf);
        p.setRg(rg);
        p.setEstadoCivil(civil);
        p.setProfissao(prof);
        p.setTelefonePrincipal(tel1);
        p.setEmail(email);
        p.setPreferenciaContato(pref);
        p.setCep(cep);
        p.setLogradouro(log);
        p.setNumeroEndereco(num);
        p.setComplemento(comp);
        p.setBairro(bairro);
        p.setCidade(cid);
        p.setUf(uf);
        p.setConvenioPlano(conv);
        p.setNumeroCarteirinha(cart);
        p.setAlergiasConhecidas(alerg);
        p.setMedicamentosEmUso(meds);
        p.setObservacoesClinicas(obs);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
