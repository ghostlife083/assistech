package br.edu.uniesp.cadastro_clientes.controller;

import br.edu.uniesp.cadastro_clientes.entity.*;
import br.edu.uniesp.cadastro_clientes.dto.*;
import br.edu.uniesp.cadastro_clientes.service.AssistechService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/ordens")
public class OrdemController {
    private final AssistechService service;
    public OrdemController(AssistechService service) { this.service = service; }
    @GetMapping
    public List<OrdemServico> listar(@RequestParam(required=false) Long clienteId, @RequestParam(required=false) StatusOrdem status) { return service.listarOrdens(clienteId, status); }
    @GetMapping("/{id}")
    public OrdemServico buscar(@PathVariable Long id) { return service.ordem(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemServico criar(@Valid @RequestBody OrdemRequest dados) { return service.salvarOrdem(null, dados); }
    @PutMapping("/{id}")
    public OrdemServico atualizar(@PathVariable Long id, @Valid @RequestBody OrdemRequest dados) { return service.salvarOrdem(id, dados); }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.excluirOrdem(id); }
    @PatchMapping("/{id}/status")
    public OrdemServico status(@PathVariable Long id, @Valid @RequestBody StatusRequest dados) { return service.alterarStatus(id, dados); }
}
