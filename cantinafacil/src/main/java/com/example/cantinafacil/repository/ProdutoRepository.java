package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.Produto;
import com.example.cantinafacil.model.StatusProduto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // 1. Busca exata pelo código (útil para leitores de código de barras ou SKU)
    Optional<Produto> findByCodigo(String codigo);

    // 2. Busca parcial pelo nome do produto (Ex: "cox" traz Coxinha)
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    // 3. Filtra produtos por categoria (Ex: "Salgados", "Bebidas")
    List<Produto> findByCategoriaIgnoreCase(String categoria);

    // 4. Filtra apenas os produtos ativos para o cardápio do dia
    List<Produto> findByStatus(StatusProduto status);
}