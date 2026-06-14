package com.example.cantinafacil.controller;

import com.example.cantinafacil.dto.LoginRequestDTO;
import com.example.cantinafacil.model.Usuario;
import com.example.cantinafacil.repository.UsuarioRepository;
import com.example.cantinafacil.security.TokenService;
import com.example.cantinafacil.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService; // ◄ 1. Descomentado e adicionado

    // 2. Injetado o TokenService no construtor
    public UsuarioController(UsuarioRepository usuarioRepository,UsuarioService usuarioService,
                             AuthenticationManager authenticationManager,
                             PasswordEncoder passwordEncoder,
                             TokenService tokenService) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequestDTO loginRequest) {
        // Valida as credenciais no Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getLogin(), loginRequest.getSenha())
        );

        // 3. Busca os dados completos do usuário autenticado para passar ao gerador
        Usuario usuario = usuarioRepository.findByLogin(loginRequest.getLogin())
                .orElseThrow(() -> new RuntimeException("Erro interno ao recuperar dados do usuário."));

        // 4. Gera o Token JWT REAL com as informações do banco
        String token = tokenService.gerarToken(usuario);

        // Retorna o token real criptografado
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<Usuario> criar(@RequestBody @Valid Usuario usuario) {
        // 1. Criptografa a senha
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        // 2. Se houver pessoa, garante a bidirecionalidade (como discutimos antes)
        if (usuario.getPessoa() != null) {
            usuario.getPessoa().setUsuario(usuario);
        }

        // 3. Salva tudo de uma vez (graças ao CascadeType.ALL)
        Usuario novoUsuario = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        usuario.setIdUsuario(id); // Garante que o ID da URL seja o usado
        return usuarioService.atualizarUsuario(usuario)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}