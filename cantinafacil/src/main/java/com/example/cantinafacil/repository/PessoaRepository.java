package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    // Agora buscamos apenas pelo nome
    List<Pessoa> findByNomeContainingIgnoreCase(String nome);

    // Opcional: Busca por CPF
    Optional<Pessoa> findByCpf(String cpf);
}