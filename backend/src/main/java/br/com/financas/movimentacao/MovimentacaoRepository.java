package br.com.financas.movimentacao;

import br.com.financas.dominio.Lancamento;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface MovimentacaoRepository
        extends JpaRepository<Movimentacao, Long>, JpaSpecificationExecutor<Movimentacao> {

    Optional<Movimentacao> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** Traz a categoria no mesmo SELECT, evitando uma consulta extra por linha (N+1). */
    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Movimentacao> findAll(Specification<Movimentacao> filtro, Pageable pagina);

    @Query("""
            select new br.com.financas.dominio.Lancamento(m.data, m.tipo, c.id, c.nome, c.cor, m.valor)
            from Movimentacao m join m.categoria c
            where m.usuario.id = :usuarioId and m.data between :inicio and :fim""")
    List<Lancamento> lancamentos(Long usuarioId, LocalDate inicio, LocalDate fim);

    @Query("""
            select m from Movimentacao m join fetch m.categoria
            where m.usuario.id = :usuarioId and m.data between :inicio and :fim
            order by m.data, m.id""")
    List<Movimentacao> doPeriodo(Long usuarioId, LocalDate inicio, LocalDate fim);
}
