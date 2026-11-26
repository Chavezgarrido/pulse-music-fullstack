package com.pulse.backend.service;

import com.pulse.backend.dto.SuscripcionRequest;
import com.pulse.backend.dto.SuscripcionResponse;
import com.pulse.backend.model.Pago;
import com.pulse.backend.model.Plan;
import com.pulse.backend.model.Suscripcion;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.repository.PagoRepository;
import com.pulse.backend.repository.PlanRepository;
import com.pulse.backend.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SuscripcionService {

    private final SuscripcionRepository suscripcionRepository;
    private final PlanRepository planRepository;
    private final PagoRepository pagoRepository;

    @Transactional
    public SuscripcionResponse suscribirPremium(Usuario usuario, SuscripcionRequest request) {
        Plan planPremium = planRepository.findByNombre("Pulse Premium")
                .orElseThrow(() -> new IllegalStateException("Plan 'Pulse Premium' no encontrado"));

        List<Suscripcion> activas = suscripcionRepository.findByUsuarioIdAndEstado(
                usuario.getId(), Suscripcion.Estado.activa
        );
        for (Suscripcion s : activas) {
            s.setEstado(Suscripcion.Estado.cancelada);
            s.setRenovacionAutomatica(false);
            s.setFechaFin(LocalDateTime.now());
        }
        suscripcionRepository.saveAll(activas);

        Suscripcion nuevaSuscripcion = Suscripcion.builder()
                .usuario(usuario)
                .plan(planPremium)
                .estado(Suscripcion.Estado.activa)
                .renovacionAutomatica(true)
                .fechaInicio(LocalDateTime.now())
                .build();

        nuevaSuscripcion = suscripcionRepository.save(nuevaSuscripcion);

        Pago.Metodo metodoPago = "mercado_pago_paypal".equalsIgnoreCase(request.metodo())
                ? Pago.Metodo.mercado_pago_paypal
                : Pago.Metodo.tarjeta;

        String ultimos4 = null;
        if (metodoPago == Pago.Metodo.tarjeta && request.numeroTarjeta() != null) {
            String digitos = request.numeroTarjeta().replaceAll("\\D", "");
            if (digitos.length() >= 4) {
                ultimos4 = digitos.substring(digitos.length() - 4);
            }
        }

        Pago pago = Pago.builder()
                .suscripcion(nuevaSuscripcion)
                .montoClp(planPremium.getPrecioClp())
                .metodo(metodoPago)
                .ultimos4(ultimos4)
                .estado(Pago.Estado.aprobado)
                .pagadoEn(LocalDateTime.now())
                .build();

        pagoRepository.save(pago);

        return new SuscripcionResponse(
                true,
                planPremium.getNombre(),
                "¡Pago procesado con éxito! Bienvenido a Pulse Premium."
        );
    }

    @Transactional
    public SuscripcionResponse cancelarPremium(Usuario usuario) {
        List<Suscripcion> activas = suscripcionRepository.findByUsuarioIdAndEstado(
                usuario.getId(), Suscripcion.Estado.activa
        );

        for (Suscripcion s : activas) {
            s.setEstado(Suscripcion.Estado.cancelada);
            s.setRenovacionAutomatica(false);
            s.setFechaFin(LocalDateTime.now());
        }
        suscripcionRepository.saveAll(activas);

        Plan planFree = planRepository.findByNombre("Pulse Free")
                .orElseThrow(() -> new IllegalStateException("Plan 'Pulse Free' no encontrado"));

        Suscripcion suscripcionFree = Suscripcion.builder()
                .usuario(usuario)
                .plan(planFree)
                .estado(Suscripcion.Estado.activa)
                .renovacionAutomatica(false)
                .fechaInicio(LocalDateTime.now())
                .build();

        suscripcionRepository.save(suscripcionFree);

        return new SuscripcionResponse(
                false,
                planFree.getNombre(),
                "Tu suscripción ha sido cancelada exitosamente."
        );
    }
}