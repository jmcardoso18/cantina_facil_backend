package com.example.cantinafacil.controller;

import com.example.cantinafacil.model.Produto;
import com.example.cantinafacil.model.StatusProduto;
import com.example.cantinafacil.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;

    public ProdutoController(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    // Listar todos os produtos (Geral)
    @GetMapping
    public ResponseEntity<List<Produto>> listarTodos() {
        return ResponseEntity.ok(produtoRepository.findAll());
    }

    // Buscar produto por ID
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Endpoint dinâmico de busca para o Caixa/PDV
    // Exemplos:
    // /api/v1/produtos/buscar?nome=suco
    // /api/v1/produtos/buscar?codigo=789123
    // /api/v1/produtos/buscar?categoria=Salgados
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarProdutos(
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "codigo", required = false) String codigo,
            @RequestParam(value = "categoria", required = false) String categoria) {

        if (codigo != null && !codigo.isBlank()) {
            return produtoRepository.findByCodigo(codigo)
                    .map(produto -> ResponseEntity.ok(List.of(produto)))
                    .orElse(ResponseEntity.notFound().build());
        }

        if (nome != null && !nome.isBlank()) {
            return ResponseEntity.ok(produtoRepository.findByNomeContainingIgnoreCase(nome));
        }

        if (categoria != null && !categoria.isBlank()) {
            return ResponseEntity.ok(produtoRepository.findByCategoriaIgnoreCase(categoria));
        }

        return ResponseEntity.badRequest().body("Informe o nome, código ou categoria para pesquisar.");
    }

    // Cadastrar novo produto (Create)
    @PostMapping
    public ResponseEntity<Produto> criar(@RequestBody @Valid Produto produto) {
        Produto novoProduto = produtoRepository.save(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoProduto);
    }

    // Atualizar produto (Update)
    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody @Valid Produto dadosAtualizados) {
        return produtoRepository.findById(id)
                .map(produtoExistente -> {
                    produtoExistente.setNome(dadosAtualizados.getNome());
                    produtoExistente.setCodigo(dadosAtualizados.getCodigo());
                    produtoExistente.setCategoria(dadosAtualizados.getCategoria());
                    produtoExistente.setPrecoUnitario(dadosAtualizados.getPrecoUnitario());
                    produtoExistente.setDescricao(dadosAtualizados.getDescricao());
                    produtoExistente.setUnidadeVenda(dadosAtualizados.getUnidadeVenda());
                    produtoExistente.setEstoqueDisponivel(dadosAtualizados.getEstoqueDisponivel());
                    produtoExistente.setStatus(dadosAtualizados.getStatus());

                    Produto salvo = produtoRepository.save(produtoExistente);
                    return ResponseEntity.ok(salvo);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Deletar produto (Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!produtoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        produtoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}