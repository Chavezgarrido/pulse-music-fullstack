package com.pulse.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MeGustaId implements Serializable {

    @Column(name = "usuario_id", columnDefinition = "INT UNSIGNED")
    private Long usuarioId;

    @Column(name = "cancion_id", columnDefinition = "BIGINT UNSIGNED")
    private Long cancionId;
}