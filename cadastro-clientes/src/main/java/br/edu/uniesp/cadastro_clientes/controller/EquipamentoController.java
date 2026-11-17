package br.edu.uniesp.cadastro_clientes.controller;

import br.edu.uniesp.cadastro_clientes.entity.*;
import br.edu.uniesp.cadastro_clientes.dto.*;
import br.edu.uniesp.cadastro_clientes.service.AssistechService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/equipamentos")
public class EquipamentoController {
    private final AssistechService service;
    public EquipamentoController(AssistechService service) { this.service = service; }
    @GetMapping
    public List<Equipamento> listar() { return service.listarEquipamentos(); }
    @GetMapping("/{id}")
    public Equipamento buscar(@PathVariable Long id) { return service.equipamento(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipamento criar(@Valid @RequestBody EquipamentoRequest dados) { return service.salvarEquipamento(null, dados); }
    @PutMapping("/{id}")
    public Equipamento atualizar(@PathVariable Long id, @Valid @RequestBody EquipamentoRequest dados) { return service.salvarEquipamento(id, dados); }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.excluirEquipamento(id); }
}
