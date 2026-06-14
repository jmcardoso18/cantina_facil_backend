package com.example.cantinafacil.controller;

import com.example.cantinafacil.dto.PessoaRequestDTO;
import com.example.cantinafacil.dto.PessoaResponseDTO;
import com.example.cantinafacil.dto.PessoaUpdateDTO;
import com.example.cantinafacil.service.PessoaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    public PessoaController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    // 1. Listar todos (Retorna DTO)
    @GetMapping
    public ResponseEntity<List<PessoaResponseDTO>> listarTodos() {
        return ResponseEntity.ok(pessoaService.listarTodos());
    }

    // 2. Buscar por ID (Retorna DTO formatado)
    @GetMapping("/{id}")
    public ResponseEntity<PessoaResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(pessoaService.buscarPessoaComDependentes(id));
    }


    // 4. Atualizar (Recebe DTO de atualização)
    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizar(@PathVariable Long id, @RequestBody PessoaUpdateDTO dto) {
        pessoaService.atualizar(id, dto);
        return ResponseEntity.noContent().build();
    }

    // 5. Deletar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pessoaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}