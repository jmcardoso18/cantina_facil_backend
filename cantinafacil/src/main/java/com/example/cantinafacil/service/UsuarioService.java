package com.example.cantinafacil.service;

import com.example.cantinafacil.dto.LoginRequestDTO;
import com.example.cantinafacil.dto.LoginResponseDTO;
import com.example.cantinafacil.model.Usuario;
import com.example.cantinafacil.repository.UsuarioRepository;
import com.example.cantinafacil.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> getAll() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> getById(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> cadastrarUsuario(Usuario usuario) {
        if (usuarioRepository.findByLogin(usuario.getLogin()).isPresent()) {
            return Optional.empty();
        }

        // Se houver uma pessoa vinculada, garante o vinculo bidirecional
        if (usuario.getPessoa() != null) {
            usuario.getPessoa().setUsuario(usuario);
        }

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return Optional.of(usuarioRepository.save(usuario));
    }

    public Optional<Usuario> atualizarUsuario(Usuario usuarioAtualizado) {
        // 1. Busca a entidade original no banco pelo ID
        Usuario usuarioExistente = usuarioRepository.findById(usuarioAtualizado.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        // 2. Valida duplicidade de Login (se estiver mudando o login)
        Optional<Usuario> usuarioComMesmoLogin = usuarioRepository.findByLogin(usuarioAtualizado.getLogin());
        if (usuarioComMesmoLogin.isPresent() && !usuarioComMesmoLogin.get().getIdUsuario().equals(usuarioAtualizado.getIdUsuario())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Login já está em uso!");
        }

        // 3. ATUALIZAÇÃO SEGURA (Ignorando o CPF da atualização)
        // Mantemos o CPF que já estava no banco, ignorando o que veio no 'usuarioAtualizado'
        usuarioExistente.setLogin(usuarioAtualizado.getLogin());

        if (usuarioAtualizado.getSenha() != null && !usuarioAtualizado.getSenha().isBlank()) {
            usuarioExistente.setSenha(passwordEncoder.encode(usuarioAtualizado.getSenha()));
        }

        // Atualiza outros campos, EXCETO o CPF da pessoa
        if (usuarioAtualizado.getPessoa() != null) {
            // Atualiza campos de pessoa que você permite, mas NÃO o CPF
            usuarioExistente.getPessoa().setNome(usuarioAtualizado.getPessoa().getNome());
            usuarioExistente.getPessoa().setTelefone(usuarioAtualizado.getPessoa().getTelefone());
            // ... set outros campos, mas NÃO set o CPF da pessoa
        }

        return Optional.of(usuarioRepository.save(usuarioExistente));
    }

    public LoginResponseDTO autenticarUsuario(LoginRequestDTO loginDto) {
        try {
            // No Spring Security, passamos o login e a senha informados no DTO
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDto.getLogin(), loginDto.getSenha())
            );

            Usuario usuario = usuarioRepository.findByLogin(loginDto.getLogin())
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado após autenticação."));


            String token = "Bearer " + jwtService.generateToken(usuario.getLogin());

            return new LoginResponseDTO(
                    usuario.getIdUsuario(),
                    usuario.getPessoa() != null ? usuario.getPessoa().getNome() : "Funcionário",
                    usuario.getLogin(), // Enviando o login String em vez de chamar getUsuario()
                    token,
                    usuario.getPerfis()
            );

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos", e);
        }
    }
}