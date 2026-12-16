package com.stravarengoefreitas.clinicaodontologica.domain.equipamento;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoController {
    private final EquipamentoRepository repository;

    public EquipamentoController(EquipamentoRepository repository) { this.repository = repository; }

    public record EquipamentoRequest(String nome, Integer quantidade, BigDecimal valorUnitario,
                                     Boolean recorrente, Integer quantidadeMensal, Integer diaCompra) {}

    @GetMapping
    public List<Equipamento> listar() { return repository.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipamento criar(@RequestBody EquipamentoRequest request) {
        Equipamento item = new Equipamento();
        preencher(item, request);
        return repository.save(item);
    }

    @PutMapping("/{id}")
    @Transactional
    public Equipamento atualizar(@PathVariable Long id, @RequestBody EquipamentoRequest request) {
        Equipamento item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        preencher(item, request);
        return repository.save(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        repository.deleteById(id);
    }

    private void preencher(Equipamento item, EquipamentoRequest request) {
        if (request.nome() == null || request.nome().isBlank() || request.nome().length() > 150
                || request.quantidade() == null || request.quantidade() < 1
                || request.valorUnitario() == null || request.valorUnitario().signum() <= 0
                || request.recorrente() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do equipamento inválidos");
        }
        if (request.recorrente() && (request.quantidadeMensal() == null || request.quantidadeMensal() < 1
                || request.diaCompra() == null || request.diaCompra() < 1 || request.diaCompra() > 28)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recorrência inválida");
        }
        item.setNome(request.nome().trim());
        item.setQuantidade(request.quantidade());
        item.setValorUnitario(request.valorUnitario());
        item.setRecorrente(request.recorrente());
        item.setQuantidadeMensal(request.recorrente() ? request.quantidadeMensal() : null);
        item.setDiaCompra(request.recorrente() ? request.diaCompra() : null);
    }
}
