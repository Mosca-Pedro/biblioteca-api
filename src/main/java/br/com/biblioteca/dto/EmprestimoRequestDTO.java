package br.com.biblioteca.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequestDTO(
        @NotNull Long livroId,
        @NotNull Long usuarioId
) {}
