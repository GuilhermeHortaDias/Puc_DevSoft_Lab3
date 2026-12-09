package br.pucminas.moedaestudantil.merito;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResgateRepository extends JpaRepository<Resgate, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Resgate r where r.id = :id")
    Optional<Resgate> bloquear(UUID id);

    @Query("select r.id from Resgate r where r.estado = :estado and r.expiraEm <= :agora order by r.expiraEm, r.id")
    List<UUID> idsPorValidade(EstadoResgate estado, Instant agora, Limit limite);
}
