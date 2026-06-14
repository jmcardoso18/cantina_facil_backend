package com.example.cantinafacil.dto;
import java.util.List;

public record PessoaUpdateDTO(
        String nome,
        String cpf,
        List<Long> idsDependentes)
{}
