package com.example.cantinafacil.controller;

import com.example.cantinafacil.dto.VendaRequestDTO;
import com.example.cantinafacil.model.Usuario;
import com.example.cantinafacil.model.Venda;
import com.example.cantinafacil.service.VendaService;
import com.example.cantinafacil.repository.VendaRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vendas")
public class VendaController {

    private final VendaService vendaService;
    private final VendaRepository vendaRepository;

    public VendaController(VendaService vendaService, VendaRepository vendaRepository) {
        this.vendaService = vendaService;
        this.vendaRepository = vendaRepository;
    }

    // 1. Realizar uma nova Venda (Create)
    // Dispara toda a lógica de bater estoque, validar saldo e salvar os itens em cascata
    @PostMapping
    public ResponseEntity<?> realizarVenda(@RequestBody @Valid VendaRequestDTO dto) {
        try {
            // Mock de funcionário temporário para associar à venda (ID 1)
            Usuario funcionarioLogado = new Usuario();
            funcionarioLogado.setIdUsuario(1L);

            Venda novaVenda = vendaService.realizarVenda(dto, funcionarioLogado);
            return ResponseEntity.status(HttpStatus.CREATED).body(novaVenda);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // 2. Buscar uma venda específica pelo ID com seus itens (Read)
    @GetMapping("/{id}")
    public ResponseEntity<Venda> buscarPorId(@PathVariable Long id) {
        Venda venda = vendaRepository.findByIdWithItens(id);
        if (venda == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(venda);
    }

    // 3. Listar o histórico de compras de um cliente específico (aluno/professor)
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<Venda>> listarPorAluno(@PathVariable Long alunoId) {
        // Certifique-se de que no VendaRepository você use o método:
        // findByAluno_IdPessoaOrderByDataHoraDesc(alunoId);
        return ResponseEntity.ok(vendaRepository.findByAluno_IdAlunoOrderByDataHoraDesc(alunoId));
    }

    // 4. Listar vendas por período (Útil para o fechamento de caixa do dia)
    // Exemplo: /api/v1/vendas/periodo?inicio=2026-06-13T00:00:00&fim=2026-06-13T23:59:59
    @GetMapping("/periodo")
    public ResponseEntity<List<Venda>> listarPorPeriodo(
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {

        List<Venda> vendasPeriodo = vendaRepository.findByDataHoraBetween(inicio, fim);
        return ResponseEntity.ok(vendasPeriodo);
    }
}