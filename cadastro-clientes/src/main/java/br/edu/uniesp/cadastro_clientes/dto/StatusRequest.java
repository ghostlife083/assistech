package br.edu.uniesp.cadastro_clientes.dto;

import jakarta.validation.constraints.*;
public record StatusRequest(@NotNull br.edu.uniesp.cadastro_clientes.entity.StatusOrdem status) {}
