package com.pulse.backend.dto;

import com.pulse.backend.model.Cancion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TrackDTO(
        @NotNull Long id,
        @NotBlank String titulo,
        @NotBlank String artista,
        String album,
        String caratula,
        String caratulaMini,
        @NotBlank String audio,
        Integer duracionRealSegundos
) {
    public static TrackDTO fromEntity(Cancion c) {
        return new TrackDTO(
                c.getId(),
                c.getTitulo(),
                c.getArtista(),
                c.getAlbum(),
                c.getCaratula(),
                c.getCaratulaMini(),
                c.getAudioPreviewUrl(),
                c.getDuracionSegundos()
        );
    }
}