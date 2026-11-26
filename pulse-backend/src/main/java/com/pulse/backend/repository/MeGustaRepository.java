package com.pulse.backend.repository;

import com.pulse.backend.model.MeGusta;
import com.pulse.backend.model.MeGustaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeGustaRepository extends JpaRepository<MeGusta, MeGustaId> {
    List<MeGusta> findByUsuarioIdOrderByCreadoEnAsc(Long usuarioId);
    boolean existsById(MeGustaId id);
    void deleteById(MeGustaId id);
}