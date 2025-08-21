package org.acme.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Interfaz para el cliente REST que consume la API externa de tipo de cambio.
 * La URL base se configura en application.properties.
 */
@Path("/tipo-cambio") // Path relativo para el endpoint
@RegisterRestClient(configKey = "tipo-cambio-api") // Clave de configuración para la URL base
public interface ExchangeRateClient {

    /**
     * Obtiene el tipo de cambio del día desde la API externa.
     *
     * @return Un objeto ExchangeRateApiResponse con la información del tipo de cambio.
     */
    @GET
    @Path("/today.json")
    // Path completo del endpoint
    ExchangeRateApiResponse getTodayExchangeRate();
}
