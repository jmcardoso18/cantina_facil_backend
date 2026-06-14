package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {


    // 2. Busca as vendas realizadas por um funcionário específico no caixa
    @Query("SELECT v FROM Venda v WHERE v.funcionario.idUsuario = :idFuncionario")
    List<Venda> findByFuncionarioId(@Param("idFuncionario") Long idFuncionario);

    // 3. Busca vendas dentro de um período (Útil para relatório diário, semanal ou mensal)
    List<Venda> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    // 4. Consulta customizada para trazer a venda com os itens já carregados (evita LazyInitializationException)
    @Query("SELECT v FROM Venda v LEFT JOIN FETCH v.itens WHERE v.idVenda = :id")
    Venda findByIdWithItens(@Param("id") Long id);

    List<Venda> findByAluno_IdAlunoOrderByDataHoraDesc(Long alunoId);
}