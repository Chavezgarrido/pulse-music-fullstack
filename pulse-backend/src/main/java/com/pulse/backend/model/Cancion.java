package com.pulse.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "canciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cancion {

    @Id
    @Column(columnDefinition = "BIGINT UNSIGNED")
    private Long id;

    @Column(nullable = false, length = 255)
    private String titulo;

    @Column(nullable = false, length = 255)
    private String artista;

    @Column(length = 255)
    private String album;

    @Column(length = 500)
    private String caratula;

    @Column(name = "caratula_mini", length = 500)
    private String caratulaMini;

    @Column(name = "audio_preview_url", nullable = false, length = 500)
    private String audioPreviewUrl;

    @Column(name = "duracion_segundos", nullable = false, columnDefinition = "INT UNSIGNED")
    @Builder.Default
    private Integer duracionSegundos = 210;
}