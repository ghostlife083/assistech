package br.edu.uniesp.cadastro_clientes.controller;

import br.edu.uniesp.cadastro_clientes.entity.*;
import br.edu.uniesp.cadastro_clientes.dto.*;
import br.edu.uniesp.cadastro_clientes.service.AssistechService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final AssistechService service;
    public ClienteController(AssistechService service) { this.service = service; }
    @GetMapping
    public List<Cliente> listar() { return service.listarClientes(); }
    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Long id) { return service.cliente(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente criar(@Valid @RequestBody ClienteRequest dados) { return service.salvarCliente(null, dados); }
    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest dados) { return service.salvarCliente(id, dados); }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.excluirCliente(id); }
}
