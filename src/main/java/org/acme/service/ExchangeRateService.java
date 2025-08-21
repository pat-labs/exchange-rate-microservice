package org.acme.service;

import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import org.acme.client.ExchangeRateClient;
import org.acme.client.ExchangeRateApiResponse;
import org.acme.model.ExchangeRateConsultation;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Servicio que encapsula la lógica de negocio para la consulta de tipo de cambio.
 * Maneja la validación del límite de consultas y el registro en la base de datos.
 */
@ApplicationScoped
public class ExchangeRateService {

    // Límite de consultas por DNI al día
    private static final int MAX_CONSULTATIONS_PER_DAY = 10;

    // Inyección del cliente REST para la API externa
    @RestClient
    ExchangeRateClient exchangeRateClient;

    /**
     * Valida si un cliente (DNI) puede realizar una nueva consulta,
     * obtiene el tipo de cambio de la API externa y registra la consulta.
     *
     * @param dni El DNI del cliente.
     * @return El objeto ExchangeRateApiResponse con el tipo de cambio del día.
     * @throws WebApplicationException Si se supera el límite de consultas o si hay un error en la consulta.
     */
    @Transactional // Asegura que las operaciones de BD sean transaccionales
    public ExchangeRateApiResponse getAndRegisterExchangeRate(String dni) {
        // 1. Validar si el DNI es nulo o vacío
        if (dni == null || dni.trim().isEmpty()) {
            throw new WebApplicationException("El DNI es obligatorio.", Response.Status.BAD_REQUEST);
        }

        LocalDate today = LocalDate.now();

        // 2. Consultar el número de consultas del cliente para hoy
        long consultationsToday = ExchangeRateConsultation.count("dni = :dni and consultationDate = :today",
                Parameters.with("dni", dni).and("today", today));

        // 3. Validar el límite de consultas
        if (consultationsToday >= MAX_CONSULTATIONS_PER_DAY) {
            throw new WebApplicationException("Ha superado el límite de " + MAX_CONSULTATIONS_PER_DAY +
                    " consultas de tipo de cambio para el DNI " + dni + " el día de hoy.",
                    Response.Status.TOO_MANY_REQUESTS); // Código de estado 429 Too Many Requests
        }

        ExchangeRateApiResponse apiResponse;
        try {
            // 4. Obtener el tipo de cambio de la API externa
            apiResponse = exchangeRateClient.getTodayExchangeRate();
        } catch (Exception e) {
            // Manejo de errores si la API externa falla
            throw new WebApplicationException("Error al obtener el tipo de cambio de la API externa: " + e.getMessage(),
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        // 5. Registrar la consulta en la base de datos
        // Usaremos el tipo de cambio de venta para el registro, como ejemplo
        ExchangeRateConsultation newConsultation = new ExchangeRateConsultation(
                dni,
                today,
                LocalTime.now(),
                apiResponse.saleRate
        );
        newConsultation.persist(); // Panache method to save the entity

        return apiResponse;
    }
}
