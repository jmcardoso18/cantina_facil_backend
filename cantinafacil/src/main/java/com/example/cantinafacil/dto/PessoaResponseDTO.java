package com.example.cantinafacil.dto;

import java.util.List;

public record PessoaResponseDTO(
        Long id,
        String nome,
        String cpf,
        List<AlunoResponseDTO> Dependentes // Apenas uma lista de IDs!
) {}

