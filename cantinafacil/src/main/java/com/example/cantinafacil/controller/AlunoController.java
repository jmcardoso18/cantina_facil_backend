package com.example.cantinafacil.controller;

import com.example.cantinafacil.dto.AlunoRequestDTO;
import com.example.cantinafacil.model.Aluno;
import com.example.cantinafacil.model.Instituicao;
import com.example.cantinafacil.model.Pessoa;
import com.example.cantinafacil.repository.AlunoRepository;
import com.example.cantinafacil.repository.InstituicaoRepository;
import com.example.cantinafacil.repository.PessoaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alunos")
public class AlunoController {

    private final AlunoRepository alunoRepository;
    private final PessoaRepository pessoaRepository;
    private final InstituicaoRepository instituicaoRepository;

    public AlunoController(AlunoRepository alunoRepository, PessoaRepository pessoaRepository, InstituicaoRepository instituicaoRepository) {
        this.alunoRepository = alunoRepository;
        this.pessoaRepository = pessoaRepository;
        this.instituicaoRepository = instituicaoRepository;
    }

    @PostMapping
    public ResponseEntity<Aluno> criar(@RequestBody AlunoRequestDTO dto) {
        // 1. Busca as entidades completas no banco pelos IDs
        List<Pessoa> listaResponsaveis = pessoaRepository.findAllById(dto.idsResponsaveis());

        Instituicao instituicao = instituicaoRepository.findById(dto.idInstituicao())
                .orElseThrow(() -> new RuntimeException("Instituição não encontrada"));

        // 2. Monta o Aluno (Entidade) com os dados reais buscados
        Aluno aluno = new Aluno();
        aluno.setNome(dto.nome());
        aluno.setSerie(dto.serie());
        aluno.setSaldo(dto.saldo());
        aluno.setResponsaveis(listaResponsaveis);
        aluno.setInstituicao(instituicao);

        // 3. Salva
        return ResponseEntity.status(HttpStatus.CREATED).body(alunoRepository.save(aluno));
    }

    @GetMapping
    public ResponseEntity<List<Aluno>> listar() {
        return ResponseEntity.ok(alunoRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aluno> buscarPorId(@PathVariable Long id) {
        return alunoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aluno> atualizar(@PathVariable Long id, @RequestBody Aluno aluno) {
        return alunoRepository.findById(id)
                .map(alunoExistente -> {
                    aluno.setIdAluno(id); // Garante que o ID mantido seja o da URL
                    return ResponseEntity.ok(alunoRepository.save(aluno));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!alunoRepository.existsById(id)) return ResponseEntity.notFound().build();
        alunoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}