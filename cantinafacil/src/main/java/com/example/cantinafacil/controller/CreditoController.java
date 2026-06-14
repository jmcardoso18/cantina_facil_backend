package com.example.cantinafacil.controller;

import com.example.cantinafacil.dto.CreditoRequestDTO;
import com.example.cantinafacil.model.Credito;
import com.example.cantinafacil.service.CreditoService;
import com.example.cantinafacil.repository.CreditoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/creditos")
public class CreditoController {

    private final CreditoService creditoService;
    private final CreditoRepository creditoRepository;

    // Injetando o service corretamente
    public CreditoController(CreditoService creditoService, CreditoRepository creditoRepository) {
        this.creditoService = creditoService;
        this.creditoRepository = creditoRepository;
    }

    @GetMapping
    public ResponseEntity<List<Credito>> listarTodos() {
        return ResponseEntity.ok(creditoRepository.findAll());
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<Credito>> listarPorAluno(@PathVariable Long alunoId) {
        return ResponseEntity.ok(creditoService.listarHistoricoPorAluno(alunoId));
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody @Valid CreditoRequestDTO dto) {
        try {
            Credito novoCredito = creditoService.adicionarCredito(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoCredito);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
