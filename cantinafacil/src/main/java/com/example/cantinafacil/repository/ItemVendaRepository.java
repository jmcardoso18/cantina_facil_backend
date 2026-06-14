package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.ItemVenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {

    // Busca todos os itens de uma venda específica
    List<ItemVenda> findByVendaIdVenda(Long vendaId);

    // Query para relatório: Busca os itens mais vendidos de um produto específico
    @Query("SELECT i FROM ItemVenda i WHERE i.produto.idProduto = :idProduto")
    List<ItemVenda> findByProdutoId(@Param("idProduto") Long idProduto);
}