package com.pulse.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pago {

    public enum Metodo {
        tarjeta, mercado_pago_paypal
    }

    public enum Estado {
        aprobado, rechazado
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "INT UNSIGNED")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "suscripcion_id", nullable = false)
    private Suscripcion suscripcion;

    @Column(name = "monto_clp", nullable = false, columnDefinition = "INT UNSIGNED")
    private Integer montoClp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('tarjeta','mercado_pago_paypal')")
    @Builder.Default
    private Metodo metodo = Metodo.tarjeta;

    @Column(length = 4, columnDefinition = "CHAR(4)")
    private String ultimos4;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('aprobado','rechazado')")
    @Builder.Default
    private Estado estado = Estado.aprobado;

    @Column(name = "pagado_en", nullable = false)
    @Builder.Default
    private LocalDateTime pagadoEn = LocalDateTime.now();
}