package com.example.cantinafacil.dto;

import com.example.cantinafacil.model.Perfil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private Long idUsuario;
    private String nome;
    private String usuario; // E-mail
    private String token;   // O Token JWT gerado
    private Set<Perfil> perfis; // Pro front saber quais telas e menus deve renderizar
}