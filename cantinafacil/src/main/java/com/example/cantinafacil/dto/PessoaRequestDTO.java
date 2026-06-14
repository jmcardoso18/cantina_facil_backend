package com.example.cantinafacil.dto;

import java.util.List;

public record PessoaRequestDTO(
        String nome,
        String cpf,
        List<Long> idsDependentes // Apenas uma lista de IDs!
) {}

