package com.example.cantinafacil.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "tb_aluno")
@Data
@NoArgsConstructor
public class Aluno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aluno")
    private Long idAluno;

    private String nome;
    private String serie;
    private BigDecimal saldo;

    @JsonIgnoreProperties("dependentes")
    @ManyToMany(mappedBy = "dependentes")
    private List<Pessoa> responsaveis = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "id_instituicao")
    private Instituicao instituicao;
}
