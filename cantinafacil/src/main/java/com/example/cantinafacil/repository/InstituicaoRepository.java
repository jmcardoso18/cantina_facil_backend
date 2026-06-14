package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.Instituicao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InstituicaoRepository extends JpaRepository<Instituicao, Long> {

    // Busca exata pelo CNPJ da escola
    Optional<Instituicao> findByCnpj(String cnpj);

    // Busca parcial pelo nome da escola (ignorando maiúsculas/minúsculas)
    List<Instituicao> findByNomeFantasiaContainingIgnoreCase(String nomeFantasia);
}