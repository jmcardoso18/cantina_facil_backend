package com.example.cantinafacil.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreditoRequestDTO(
        @NotNull(message = "O ID do aluno é obrigatório")
        Long idAluno,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal valor,

        Long idUsuarioOperador // Opcional (caso seja recarga no balcão)
) {}