package com.example.cantinafacil.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cantinafacil.model.Usuario;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>{

    // Busca simples apenas pelo e-mail/usuário
	Optional<Usuario> findByLogin(String usuario);

    // O JOIN FETCH traz os perfis/roles na mesma consulta, impedindo o erro de Lazy Load no Spring Security
    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.perfis WHERE u.login = :login")
    Optional<Usuario> findByLoginWithPerfis(@Param("login") String login);

}