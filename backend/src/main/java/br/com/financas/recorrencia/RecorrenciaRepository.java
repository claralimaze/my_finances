package br.com.financas.recorrencia;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface RecorrenciaRepository extends JpaRepository<Recorrencia, Long> {
    @Query("select r from Recorrencia r join fetch r.categoria where r.usuario.id = :usuarioId order by r.ativa desc, r.descricao")
    List<Recorrencia> doUsuario(Long usuarioId);

    Optional<Recorrencia> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("select r.id from Recorrencia r where r.ativa = true and r.geradaAte < :hoje and (r.fim is null or r.fim > r.geradaAte)")
    List<Long> idsPendentes(LocalDate hoje);

    /** Trava a linha: se dois servidores rodarem a rotina juntos, o segundo espera e não duplica. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Recorrencia r where r.id = :id")
    Optional<Recorrencia> buscarTravando(Long id);
}
