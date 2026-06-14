package com.example.cantinafacil.repository;

import com.example.cantinafacil.model.Credito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CreditoRepository extends JpaRepository<Credito, Long> {

    // 2. Busca uma recarga pelo ID único do Pix/Cartão (evita processar o mesmo pagamento duas vezes)
    Optional<Credito> findByTransacaoGatewayId(String transacaoGatewayId);

    // 3. Busca recargas inseridas manualmente por um funcionário específico no balcão
    @Query("SELECT c FROM Credito c WHERE c.usuarioOperador.idUsuario = :id")
    List<Credito> findByUsuarioOperadorId(@Param("id") Long id);

    List<Credito> findByAluno_IdAlunoOrderByDataHoraDesc(Long idAluno);
}