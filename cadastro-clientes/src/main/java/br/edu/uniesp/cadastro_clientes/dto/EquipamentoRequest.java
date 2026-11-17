package br.edu.uniesp.cadastro_clientes.dto;

import jakarta.validation.constraints.*;
public record EquipamentoRequest(@NotBlank @Size(max=80) String tipo, @NotBlank @Size(max=80) String marca, @NotBlank @Size(max=120) String modelo, @NotNull @Positive Long clienteId) {}
