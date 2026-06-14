package com.example.cantinafacil.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_produto")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduto;

    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 150)
    private String nome;

    @NotBlank(message = "O código é obrigatório")
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @NotBlank(message = "A categoria é obrigatória")
    @Column(nullable = false, length = 100)
    private String categoria;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.00")
    @Column(nullable = false, name = "preco_unitario", precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @NotBlank(message = "A unidade de venda é obrigatória")
    @Column(nullable = false, name = "unidade_venda", length = 50)
    private String unidadeVenda;

    @Min(value = 0, message = "O estoque não pode ser negativo")
    @Column(nullable = false, name = "estoque_disponivel")
    private Integer estoqueDisponivel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProduto status;
}