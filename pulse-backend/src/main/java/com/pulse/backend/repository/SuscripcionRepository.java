package com.pulse.backend.repository;

import com.pulse.backend.model.Suscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    @Query("""
        SELECT COUNT(s) > 0 FROM Suscripcion s
        WHERE s.usuario.id = :usuarioId
          AND s.estado = 'activa'
          AND s.plan.nombre = 'Pulse Premium'
    """)
    boolean isUsuarioPremium(@Param("usuarioId") Long usuarioId);

    List<Suscripcion> findByUsuarioIdAndEstado(Long usuarioId, Suscripcion.Estado estado);

    Optional<Suscripcion> findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
            Long usuarioId, Suscripcion.Estado estado
    );
}