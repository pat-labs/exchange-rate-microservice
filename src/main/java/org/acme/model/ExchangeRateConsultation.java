package org.acme.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "exchange_rate_consultation")
public class ExchangeRateConsultation extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // DNI del cliente que realizó la consulta
    @Column(nullable = false)
    public String dni;

    // Fecha en que se realizó la consulta
    @Column(nullable = false)
    public LocalDate consultationDate;

    // Hora en que se realizó la consulta
    @Column(nullable = false)
    public LocalTime consultationTime;

    // Tipo de cambio registrado en el momento de la consulta (valor de venta, por ejemplo)
    @Column(nullable = false)
    public BigDecimal exchangeRate;

    /**
     * Constructor por defecto requerido por JPA.
     */
    public ExchangeRateConsultation() {
    }

    /**
     * Constructor para crear una nueva consulta de tipo de cambio.
     *
     * @param dni              El DNI del cliente.
     * @param consultationDate La fecha de la consulta.
     * @param consultationTime La hora de la consulta.
     * @param exchangeRate     El tipo de cambio registrado.
     */
    public ExchangeRateConsultation(String dni, LocalDate consultationDate, LocalTime consultationTime, BigDecimal exchangeRate) {
        this.dni = dni;
        this.consultationDate = consultationDate;
        this.consultationTime = consultationTime;
        this.exchangeRate = exchangeRate;
    }
}
