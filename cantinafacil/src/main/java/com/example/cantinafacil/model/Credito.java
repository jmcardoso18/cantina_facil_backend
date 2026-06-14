package com.example.cantinafacil.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_credito")
@Data
@NoArgsConstructor
public class Credito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_credito")
    private Long idCredito;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, name = "data_hora")
    private LocalDateTime dataHora = LocalDateTime.now();

    @Column(name = "transacao_gateway_id", unique = true)
    private String transacaoGatewayId;

    // Vinculado diretamente ao Aluno (quem possui o saldo)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", nullable = false)
    private Aluno aluno;

    // Quem realizou a recarga no balcão (opcional se for via Pix)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_operador")
    private Usuario usuarioOperador;
}