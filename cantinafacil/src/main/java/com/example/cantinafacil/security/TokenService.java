package com.example.cantinafacil.security;

import com.example.cantinafacil.model.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

@Service
public class TokenService {

    @Autowired
    private JwtSecretConfig jwtSecretConfig; // Única fonte da verdade

    public String gerarToken(Usuario usuario) {
        // Agora usamos a chave centralizada do JwtSecretConfig
        java.security.Key key = jwtSecretConfig.getSigningKey();

        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + (2 * 60 * 60 * 1000));

        String roles = usuario.getPerfis().stream()
                .map(Enum::name)
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .setIssuer("cantinafacil-api")
                .setSubject(usuario.getLogin())
                .claim("roles", roles)
                .setIssuedAt(agora)
                .setExpiration(expiracao)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}