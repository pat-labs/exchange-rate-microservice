package org.acme.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Clase POJO para mapear la respuesta JSON de la API externa de tipo de cambio.
 * free.e-api.net.pe/tipo-cambio/today.json
 */
@JsonIgnoreProperties(ignoreUnknown = true) // Ignorar propiedades no mapeadas
public class ExchangeRateApiResponse {

    @JsonProperty("compra")
    public BigDecimal purchaseRate; // Tipo de cambio de compra

    @JsonProperty("venta")
    public BigDecimal saleRate;     // Tipo de cambio de venta (usaremos este para registrar)

    @JsonProperty("origen")
    public String source;           // Origen del tipo de cambio (ej. Sunat, SBS)

    @JsonProperty("moneda")
    public String currency;         // Moneda (ej. USD)

    @JsonProperty("fecha")
    public LocalDate date;          // Fecha del tipo de cambio

    /**
     * Constructor por defecto.
     */
    public ExchangeRateApiResponse() {
    }

    /**
     * Constructor para inicializar todos los campos.
     *
     * @param purchaseRate Tipo de cambio de compra.
     * @param saleRate     Tipo de cambio de venta.
     * @param source       Origen del tipo de cambio.
     * @param currency     Moneda.
     * @param date         Fecha del tipo de cambio.
     */
    public ExchangeRateApiResponse(BigDecimal purchaseRate, BigDecimal saleRate, String source, String currency, LocalDate date) {
        this.purchaseRate = purchaseRate;
        this.saleRate = saleRate;
        this.source = source;
        this.currency = currency;
        this.date = date;
    }
}
