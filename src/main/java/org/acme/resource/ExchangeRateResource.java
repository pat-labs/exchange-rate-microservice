package org.acme.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.client.ExchangeRateApiResponse;
import org.acme.service.ExchangeRateService;

/**
 * Recurso REST para la consulta de tipo de cambio.
 * Define el endpoint GET para la funcionalidad.
 */
@Path("/exchange-rate")
public class ExchangeRateResource {

    @Inject
    ExchangeRateService exchangeRateService; // Inyección del servicio de tipo de cambio

    /**
     * Endpoint GET para consultar el tipo de cambio del día.
     *
     * @param dni El DNI del cliente (obligatorio como QueryParam).
     * @return Un objeto Response que contiene el tipo de cambio o un mensaje de error.
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON) // Produce respuestas en formato JSON
    public Response getTodayExchangeRate(@QueryParam("dni") String dni) {
        try {
            // Llama al servicio para obtener y registrar el tipo de cambio
            ExchangeRateApiResponse response = exchangeRateService.getAndRegisterExchangeRate(dni);
            return Response.ok(response).build(); // Retorna 200 OK con el tipo de cambio
        } catch (jakarta.ws.rs.WebApplicationException e) {
            // Captura excepciones lanzadas por el servicio (ej. límite excedido, DNI nulo)
            // y retorna el estado HTTP y mensaje correspondientes
            return Response.status(e.getResponse().getStatus())
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            // Captura cualquier otra excepción inesperada
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Ocurrió un error inesperado: " + e.getMessage())
                    .build();
        }
    }
}
