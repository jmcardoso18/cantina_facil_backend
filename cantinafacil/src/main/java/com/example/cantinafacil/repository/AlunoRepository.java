package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    // Filtra alunos por instituição (usado pelo Operador)
    List<Aluno> findByInstituicao_IdInstituicao(Long idInstituicao);

    // Filtra alunos pelo ID do Responsável (usado pelo Responsável)
    List<Aluno> findByResponsaveis_IdPessoa(Long idResponsavel);
}