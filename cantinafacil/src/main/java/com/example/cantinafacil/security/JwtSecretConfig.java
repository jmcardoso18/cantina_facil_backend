package com.example.cantinafacil.security;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class JwtSecretConfig {

    @Value("${api.security.token.secret:minha-chave-secreta-super-protegida-da-cantina-facil}")
    private String secret;

    public Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}