package com.example.cantinafacil.service;

import com.example.cantinafacil.dto.ItemVendaDTO;
import com.example.cantinafacil.dto.VendaRequestDTO;
import com.example.cantinafacil.model.*;
import com.example.cantinafacil.repository.AlunoRepository;
import com.example.cantinafacil.repository.PessoaRepository;
import com.example.cantinafacil.repository.ProdutoRepository;
import com.example.cantinafacil.repository.VendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Service
@RequiredArgsConstructor
public class VendaService {

    private final VendaRepository vendaRepository;
    private final AlunoRepository alunoRepository;
    private final ProdutoRepository produtoRepository;


    @Transactional
    public Venda realizarVenda(VendaRequestDTO dto, Usuario funcionario) {
        // 1. Busca o Aluno
        Aluno aluno = alunoRepository.findById(dto.idAluno())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado para processar venda."));

        Venda venda = new Venda();
        venda.setAluno(aluno);
        venda.setFuncionario(funcionario);
        venda.setDataHora(LocalDateTime.now());

        BigDecimal valorTotalVenda = BigDecimal.ZERO;

        // 2. Processar itens do DTO
        for (ItemVendaDTO itemDto : dto.itens()) {
            Produto produto = produtoRepository.findById(itemDto.idProduto())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado: ID " + itemDto.idProduto()));

            if (produto.getEstoqueDisponivel() < itemDto.quantidade()) {
                throw new RuntimeException("Estoque insuficiente para: " + produto.getNome()
                        + ". Disponível: " + produto.getEstoqueDisponivel());
            }

            // Abate o estoque
            produto.setEstoqueDisponivel(produto.getEstoqueDisponivel() - itemDto.quantidade());
            produtoRepository.save(produto);

            // Monta a entidade relacional
            ItemVenda item = new ItemVenda();
            item.setVenda(venda);
            item.setProduto(produto);
            item.setQuantidade(itemDto.quantidade());
            item.setPrecoUnitario(produto.getPrecoUnitario());
            item.calcularSubtotal();

            venda.getItens().add(item);
            valorTotalVenda = valorTotalVenda.add(item.getSubtotal());
        }

        venda.setValorTotal(valorTotalVenda);

        // 3. Validar Saldo
        if (aluno.getSaldo().compareTo(venda.getValorTotal()) < 0) {
            throw new RuntimeException("Saldo insuficiente! O aluno possui apenas R$ " + aluno.getSaldo());
        }

        // 4. Abater Saldo
        aluno.setSaldo(aluno.getSaldo().subtract(venda.getValorTotal()));
        alunoRepository.save(aluno);

        return vendaRepository.save(venda);
    }
}