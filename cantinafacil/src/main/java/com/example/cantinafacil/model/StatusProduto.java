package com.example.cantinafacil.model;

public enum StatusProduto {

    DISPONIVEL("Disponível"),
    INDISPONIVEL("Indisponível"),
    ESGOTADO("Esgotado");

    private final String descricao;

    StatusProduto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}