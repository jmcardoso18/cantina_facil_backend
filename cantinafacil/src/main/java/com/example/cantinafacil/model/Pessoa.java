package com.example.cantinafacil.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "tb_pessoa")
@Data
@NoArgsConstructor
public class Pessoa {

    public void adicionarDependente(Aluno aluno) {
        this.dependentes.add(aluno);
        aluno.getResponsaveis().add(this); // Atualiza o outro lado!
    }

    public void removerDependente(Aluno aluno) {
        this.dependentes.remove(aluno);
        aluno.getResponsaveis().remove(this); // Atualiza o outro lado!
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pessoa")
    private Long idPessoa;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false, unique = true)
    private String cpf;
    private String rua;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;
    private String telefone;
    private String email;

    @ManyToMany
    @JoinTable(
            name = "tb_vinculo_responsavel", // Nome da tabela que o JPA vai criar
            joinColumns = @JoinColumn(name = "id_responsavel"), // Coluna que aponta para Pessoa
            inverseJoinColumns = @JoinColumn(name = "id_aluno") // Coluna que aponta para Aluno
    )
    private List<Aluno> dependentes = new ArrayList<>();


    // O dono da relação é o Usuario, aqui apenas mapeamos
    @OneToOne(mappedBy = "pessoa", cascade = CascadeType.ALL) // Aponta para o campo 'pessoa' em Usuario
    private Usuario usuario;
}