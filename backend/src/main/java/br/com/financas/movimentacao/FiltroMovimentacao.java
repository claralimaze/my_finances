package br.com.financas.movimentacao;

import br.com.financas.dominio.TipoMovimentacao;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Todos os campos são opcionais; só entra no WHERE o que foi preenchido. */
public record FiltroMovimentacao(LocalDate inicio, LocalDate fim, Long categoriaId, TipoMovimentacao tipo, String busca) {

    Specification<Movimentacao> paraUsuario(Long usuarioId) {
        return (m, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            condicoes.add(cb.equal(m.get("usuario").get("id"), usuarioId));
            if (inicio != null) condicoes.add(cb.greaterThanOrEqualTo(m.<LocalDate>get("data"), inicio));
            if (fim != null) condicoes.add(cb.lessThanOrEqualTo(m.<LocalDate>get("data"), fim));
            if (categoriaId != null) condicoes.add(cb.equal(m.get("categoria").get("id"), categoriaId));
            if (tipo != null) condicoes.add(cb.equal(m.get("tipo"), tipo));
            if (busca != null && !busca.isBlank()) {
                String termo = busca.strip().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                condicoes.add(cb.like(cb.lower(m.<String>get("descricao")), "%" + termo + "%", '\\'));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }
}
