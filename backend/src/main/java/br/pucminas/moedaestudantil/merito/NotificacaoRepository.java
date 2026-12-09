package br.pucminas.moedaestudantil.merito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.UUID;
import java.util.Optional;
import java.time.Instant;
public interface NotificacaoRepository extends JpaRepository<NotificacaoEmail, UUID> {
    @Query(value = """
        select * from notificacao where estado in ('PENDENTE', 'FALHA') and proxima_tentativa <= :agora
        order by proxima_tentativa, id limit 1 for update skip locked
        """, nativeQuery = true)
    Optional<NotificacaoEmail> proximaPendente(Instant agora);
}
