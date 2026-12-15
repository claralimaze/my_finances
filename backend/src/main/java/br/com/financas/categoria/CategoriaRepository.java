package br.com.financas.categoria;

import br.com.financas.dominio.TipoMovimentacao;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByUsuarioIdOrderByTipoAscNomeAsc(Long usuarioId);

    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);

    Optional<Categoria> findByUsuarioIdAndTipoAndNomeIgnoreCase(Long usuarioId, TipoMovimentacao tipo, String nome);

    @Query(nativeQuery = true, value = """
            select exists (select 1 from movimentacao where categoria_id = :id)
                or exists (select 1 from recorrencia where categoria_id = :id)
                or exists (select 1 from orcamento where categoria_id = :id)""")
    boolean estaEmUso(Long id);
}
