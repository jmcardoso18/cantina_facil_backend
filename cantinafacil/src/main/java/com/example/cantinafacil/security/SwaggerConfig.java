package com.example.cantinafacil.security;

import io.jsonwebtoken.io.Decoders;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Cantina Fácil API")
                        .version("v1.0")
                        .description("Sistema de gerenciamento de vendas e controle de saldo para cantinas escolares.")
                        .contact(new Contact()
                                .name("Suporte Cantina Fácil")
                                .email("jmc18.ads@gmail.com")))

                // ADICIONE ESTA LINHA: Ela diz ao Swagger para aplicar esse esquema em tudo
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))

                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Insira o token JWT gerado no login.")));
    }
}