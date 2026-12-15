package br.com.financas.orcamento;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    @Query("select o from Orcamento o left join fetch o.categoria where o.usuario.id = :usuarioId and o.mes = :mes")
    List<Orcamento> doMes(Long usuarioId, LocalDate mes);

    Optional<Orcamento> findByIdAndUsuarioId(Long id, Long usuarioId);
}
