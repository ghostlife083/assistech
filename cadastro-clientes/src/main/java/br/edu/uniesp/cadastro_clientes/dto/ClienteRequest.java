package br.edu.uniesp.cadastro_clientes.dto;

import jakarta.validation.constraints.*;
public record ClienteRequest(@NotBlank @Size(max=120) String nome, @NotBlank @Email @Size(max=150) String email, @NotBlank @Size(max=30) String telefone) {}
