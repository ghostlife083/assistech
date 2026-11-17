package br.edu.uniesp.cadastro_clientes.dto;

import jakarta.validation.constraints.*;
public record OrdemRequest(@NotNull @Positive Long equipamentoId, @NotBlank @Size(max=255) String defeito, @NotNull @DecimalMin("0.00") @Digits(integer=10, fraction=2) java.math.BigDecimal valor) {}
