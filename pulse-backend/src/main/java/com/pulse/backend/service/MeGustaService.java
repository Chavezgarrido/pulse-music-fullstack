package com.pulse.backend.service;

import com.pulse.backend.dto.TrackDTO;
import com.pulse.backend.model.Cancion;
import com.pulse.backend.model.MeGusta;
import com.pulse.backend.model.MeGustaId;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.repository.CancionRepository;
import com.pulse.backend.repository.MeGustaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MeGustaService {

    private final MeGustaRepository meGustaRepository;
    private final CancionRepository cancionRepository;

    @Transactional(readOnly = true)
    public List<TrackDTO> obtenerMisMeGusta(Usuario usuario) {
        return meGustaRepository.findByUsuarioIdOrderByCreadoEnAsc(usuario.getId())
                .stream()
                .map(mg -> TrackDTO.fromEntity(mg.getCancion()))
                .toList();
    }

    @Transactional
    public List<TrackDTO> toggleLike(Usuario usuario, TrackDTO trackDto) {
        MeGustaId id = new MeGustaId(usuario.getId(), trackDto.id());

        if (meGustaRepository.existsById(id)) {
            meGustaRepository.deleteById(id);
        } else {
            Cancion cancion = cancionRepository.findById(trackDto.id())
                    .orElseGet(() -> cancionRepository.save(
                            Cancion.builder()
                                    .id(trackDto.id())
                                    .titulo(trackDto.titulo())
                                    .artista(trackDto.artista())
                                    .album(trackDto.album())
                                    .caratula(trackDto.caratula())
                                    .caratulaMini(trackDto.caratulaMini())
                                    .audioPreviewUrl(trackDto.audio())
                                    .duracionSegundos(
                                            trackDto.duracionRealSegundos() != null ? trackDto.duracionRealSegundos() : 210
                                    )
                                    .build()
                    ));

            MeGusta nuevoLike = MeGusta.builder()
                    .id(id)
                    .usuario(usuario)
                    .cancion(cancion)
                    .build();

            meGustaRepository.save(nuevoLike);
        }

        return obtenerMisMeGusta(usuario);
    }
}