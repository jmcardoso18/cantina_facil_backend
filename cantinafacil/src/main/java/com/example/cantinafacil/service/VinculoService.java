package com.example.cantinafacil.service;

import com.example.cantinafacil.dto.AlunoResponseDTO;
import com.example.cantinafacil.dto.PessoaResponseDTO;
import com.example.cantinafacil.model.Aluno;
import com.example.cantinafacil.model.Pessoa;
import com.example.cantinafacil.repository.AlunoRepository;
import com.example.cantinafacil.repository.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VinculoService {

    private final PessoaRepository pr;
    private final AlunoRepository ar;

    // Injeção de dependência via construtor
    public VinculoService(PessoaRepository pr, AlunoRepository ar) {
        this.pr = pr;
        this.ar = ar;
    }

    @Transactional
    public void vincularResponsavelAoAluno(Long idPessoa, Long idAluno) {
        Pessoa p = pr.findById(idPessoa).orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));
        Aluno a = ar.findById(idAluno).orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        p.adicionarDependente(a); // Método utilitário que você já possui no Model
        pr.save(p);
    }

    // 1. Busca Geral
    public List<PessoaResponseDTO> listarTodosOsVinculos() {
        return pr.findAll().stream()
                .map(p -> converterParaPessoaDTO(p))
                .collect(Collectors.toList());
    }

    // 2. Busca por ID da Pessoa
    public PessoaResponseDTO buscarPessoaComDependentes(Long idPessoa) {
        Pessoa p = pr.findById(idPessoa).orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));
        return converterParaPessoaDTO(p);
    }

    // 3. Busca por ID do Aluno
    public AlunoResponseDTO buscarAlunoComResponsaveis(Long idAluno) {
        Aluno a = ar.findById(idAluno).orElseThrow(() -> new RuntimeException("Aluno não encontrado"));
        return converterParaAlunoDTO(a);
    }

    // --- Métodos Auxiliares de Conversão (Mapeamento para os DTOs corrigidos) ---

    private PessoaResponseDTO converterParaPessoaDTO(Pessoa p) {
        List<AlunoResponseDTO> dependentesDTO = p.getDependentes().stream()
                .map(this::converterParaAlunoDTO)
                .collect(Collectors.toList());

        return new PessoaResponseDTO(p.getIdPessoa(), p.getNome(), p.getCpf(), dependentesDTO);
    }

    private AlunoResponseDTO converterParaAlunoDTO(Aluno a) {
        // Extrai os IDs de quem é responsável por esse aluno específico
        List<Long> idsResponsaveis = a.getResponsaveis().stream()
                .map(Pessoa::getIdPessoa)
                .collect(Collectors.toList());

        return new AlunoResponseDTO(
                a.getNome(),
                a.getSerie(),
                a.getSaldo(),
                a.getInstituicao() != null ? a.getInstituicao().getIdInstituicao() : null,
                idsResponsaveis
        );
    }
}