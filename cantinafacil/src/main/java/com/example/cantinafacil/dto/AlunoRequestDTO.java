package com.example.cantinafacil.dto;

import java.math.BigDecimal;
import java.util.List;

public record AlunoRequestDTO(
        String nome,
        String serie,
        BigDecimal saldo,
        Long idInstituicao,
        List<Long> idsResponsaveis // Recebe apenas os IDs!
) {}