package com.example.cantinafacil.controller;

import com.example.cantinafacil.dto.PessoaResponseDTO;
import com.example.cantinafacil.dto.AlunoResponseDTO;
import com.example.cantinafacil.service.VinculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vinculos")
public class VinculoController {

    private final VinculoService vinculoService;

    // Injeção via construtor (mais seguro e testável)
    public VinculoController(VinculoService vinculoService) {
        this.vinculoService = vinculoService;
    }
    // Seu POST atual permanece igual
    @PostMapping("/{idPessoa}/aluno/{idAluno}")
    public ResponseEntity<Void> criarVinculo(@PathVariable Long idPessoa, @PathVariable Long idAluno) {
        vinculoService.vincularResponsavelAoAluno(idPessoa, idAluno);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint dinâmico.
     * Exemplos de uso no navegador/Postman:
     * - /api/v1/vinculos                        -> Traz todas as pessoas com seus dependentes
     * - /api/v1/vinculos?idPessoa=1             -> Traz os dados da pessoa 1 e seus dependentes
     * - /api/v1/vinculos?idAluno=5              -> Traz os dados do aluno 5 específicos
     */
    @GetMapping
    public ResponseEntity<?> listarVinculos(
            @RequestParam(required = false) Long idPessoa,
            @RequestParam(required = false) Long idAluno) {

        // Se passar o ID da pessoa, busca aquela pessoa específica com os filhos
        if (idPessoa != null) {
            PessoaResponseDTO pessoa = vinculoService.buscarPessoaComDependentes(idPessoa);
            return ResponseEntity.ok(pessoa);
        }

        // Se passar o ID do aluno, busca os dados daquele aluno (e os IDs dos responsáveis dele)
        if (idAluno != null) {
            AlunoResponseDTO aluno = vinculoService.buscarAlunoComResponsaveis(idAluno);
            return ResponseEntity.ok(aluno);
        }

        // Se não passar parâmetro nenhum, traz a listagem geral do sistema
        List<PessoaResponseDTO> todosOsVinculos = vinculoService.listarTodosOsVinculos();
        return ResponseEntity.ok(todosOsVinculos);
    }
}