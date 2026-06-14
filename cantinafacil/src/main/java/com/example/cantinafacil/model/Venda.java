package com.example.cantinafacil.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_venda")
@Data
@NoArgsConstructor
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venda")
    private Long idVenda;

    @Column(nullable = false, name = "data_hora")
    private LocalDateTime dataHora = LocalDateTime.now();

    @Column(nullable = false, name = "valor_total", precision = 10, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    // Quem operou o caixa
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_funcionario_id", nullable = false)
    private Usuario funcionario;

    // Quem consumiu o lanche
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", nullable = false)
    private Aluno aluno; // Refatorado para Aluno

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemVenda> itens = new ArrayList<>();

    @PrePersist
    @PreUpdate
    public void calcularValorTotal() {
        if (this.itens != null && !this.itens.isEmpty()) {
            this.valorTotal = this.itens.stream()
                    .map(item -> {
                        // Garante que o subtotal do item esteja calculado
                        if (item.getSubtotal() == null) {
                            item.calcularSubtotal();
                        }
                        return item.getSubtotal();
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
}