package com.pulse.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "me_gusta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeGusta {

    @EmbeddedId
    private MeGustaId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("usuarioId")
    @JoinColumn(name = "usuario_id", columnDefinition = "INT UNSIGNED")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("cancionId")
    @JoinColumn(name = "cancion_id", columnDefinition = "BIGINT UNSIGNED")
    private Cancion cancion;

    @Column(name = "creado_en", nullable = false, updatable = false, insertable = false)
    private LocalDateTime creadoEn;
}