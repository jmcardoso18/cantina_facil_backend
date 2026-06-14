package com.example.cantinafacil.controller;

import com.example.cantinafacil.model.Aluno;
import com.example.cantinafacil.model.Instituicao;
import com.example.cantinafacil.repository.InstituicaoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/instituicoes")
public class InstituicaoController {

    private final InstituicaoRepository instituicaoRepository;

    public InstituicaoController(InstituicaoRepository instituicaoRepository) {
        this.instituicaoRepository = instituicaoRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Instituicao> buscarPorId(@PathVariable Long id) {
        return instituicaoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Endpoint para buscar alunos de uma instituição específica
    // Isso é vital para o Operador da Cantina Fácil
    @GetMapping("/{id}/alunos")
    public ResponseEntity<List<Aluno>> listarAlunosDaInstituicao(@PathVariable Long id) {
        return instituicaoRepository.findById(id)
                .map(inst -> ResponseEntity.ok(inst.getAlunos()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Instituicao> criar(@RequestBody @Valid Instituicao instituicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(instituicaoRepository.save(instituicao));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Instituicao> atualizar(@PathVariable Long id, @RequestBody @Valid Instituicao dados) {
        return instituicaoRepository.findById(id)
                .map(inst -> {
                    inst.setRazaoSocial(dados.getRazaoSocial());
                    inst.setNomeFantasia(dados.getNomeFantasia());
                    inst.setCnpj(dados.getCnpj());
                    inst.setTelefone(dados.getTelefone());
                    inst.setEmail(dados.getEmail());
                    // ... setar demais campos
                    return ResponseEntity.ok(instituicaoRepository.save(inst));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!instituicaoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        instituicaoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}