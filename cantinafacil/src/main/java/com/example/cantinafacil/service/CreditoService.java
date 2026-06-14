package com.example.cantinafacil.service;

import com.example.cantinafacil.dto.CreditoRequestDTO;
import com.example.cantinafacil.model.Aluno;
import com.example.cantinafacil.model.Credito;
import com.example.cantinafacil.model.Usuario;
import com.example.cantinafacil.repository.AlunoRepository;
import com.example.cantinafacil.repository.CreditoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditoService {

    private final CreditoRepository creditoRepository;
    private final AlunoRepository alunoRepository;

    @Transactional
    public Credito adicionarCredito(CreditoRequestDTO dto) {
        // 1. Busca o Aluno pelo ID vindo do DTO
        Aluno aluno = alunoRepository.findById(dto.idAluno())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado para realizar a recarga."));

        // 2. Cria a entidade Crédito para o histórico
        Credito credito = new Credito();
        credito.setAluno(aluno);
        credito.setValor(dto.valor());
        credito.setDataHora(LocalDateTime.now());

        // 3. Se houver um operador logado/enviado, vincula ele
        if (dto.idUsuarioOperador() != null) {
            Usuario operador = new Usuario();
            operador.setIdUsuario(dto.idUsuarioOperador());
            credito.setUsuarioOperador(operador);
        }

        // 4. A MÁGICA DO UPDATE: Soma o saldo atual com o valor recebido
        BigDecimal novoSaldo = aluno.getSaldo().add(dto.valor());
        aluno.setSaldo(novoSaldo);

        // Como 'aluno' foi buscado pelo repository, esse save() fará o UPDATE apenas do saldo no banco
        alunoRepository.save(aluno);

        // 5. Salva o histórico da transação de crédito
        return creditoRepository.save(credito);
    }
    public List<Credito> listarHistoricoPorAluno(Long idAluno) {
        return creditoRepository.findByAluno_IdAlunoOrderByDataHoraDesc(idAluno);
    }
}