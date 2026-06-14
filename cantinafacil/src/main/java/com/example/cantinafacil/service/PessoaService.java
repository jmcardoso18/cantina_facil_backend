package com.example.cantinafacil.service;

import com.example.cantinafacil.dto.*;
import com.example.cantinafacil.model.*;
import com.example.cantinafacil.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PessoaService {

    private final PessoaRepository pr;
    private final AlunoRepository ar;

    public PessoaService(PessoaRepository pr, AlunoRepository ar) {
        this.pr = pr;
        this.ar = ar;
    }

    public List<PessoaResponseDTO> listarTodos() {
        return pr.findAll().stream()
                .map(p -> buscarPessoaComDependentes(p.getIdPessoa()))
                .collect(Collectors.toList());
    }

    public PessoaResponseDTO buscarPessoaComDependentes(Long id) {
        Pessoa p = pr.findById(id).orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));

        List<AlunoResponseDTO> lista = p.getDependentes().stream()
                .map(a -> new AlunoResponseDTO(a.getNome(), a.getSerie(), a.getSaldo(), a.getInstituicao().getIdInstituicao(), List.of()))
                .collect(Collectors.toList());

        return new PessoaResponseDTO(p.getIdPessoa(), p.getNome(), p.getCpf(), lista);
    }

    @Transactional
    public PessoaResponseDTO salvar(PessoaRequestDTO dto) {
        Pessoa p = new Pessoa();
        p.setNome(dto.nome());
        p.setCpf(dto.cpf());

        // Se idsDependentes já é uma lista de IDs (Long), use diretamente:
        List<Aluno> alunos = ar.findAllById(dto.idsDependentes());
        alunos.forEach(p::adicionarDependente);

        Pessoa salvo = pr.save(p);
        return buscarPessoaComDependentes(salvo.getIdPessoa());
    }

    @Transactional
    public void atualizar(Long id, PessoaUpdateDTO dto) {
        Pessoa p = pr.findById(id).orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));
        p.setNome(dto.nome());
        p.setCpf(dto.cpf());

        List<Aluno> novos = ar.findAllById(dto.idsDependentes());
        p.getDependentes().clear();
        p.getDependentes().addAll(novos);
        pr.save(p);
    }

    public void deletar(Long id) {
        pr.deleteById(id);
    }
}