package com.example.cantinafacil.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDTO {

    @NotBlank(message = "O usuário é obrigatório!")
    private String Login;

    @NotBlank(message = "A senha é obrigatória!")
    private String senha;
}