package com.example.cantinafacil.dto;

import java.util.List;

public record VendaRequestDTO(
        Long idAluno,
        List<ItemVendaDTO> itens
) {}