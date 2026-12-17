package com.oriontek.clients;

import com.jayway.jsonpath.JsonPath;
import com.oriontek.clients.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de integración: levantan la aplicación completa (con H2 en memoria)
 * y hacen peticiones HTTP reales a los endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ClientsApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void cleanDatabase() {
        clientRepository.deleteAll();
    }

    private static final String CLIENT_WITH_ADDRESSES = """
            {
              "firstName": "Juan",
              "lastName": "Pérez",
              "email": "juan@example.com",
              "phone": "809-555-1234",
              "addresses": [
                { "street": "Calle 1 #10", "city": "Santo Domingo", "country": "República Dominicana" },
                { "street": "Av. Duarte #25", "city": "Santiago", "country": "República Dominicana" }
              ]
            }
            """;

    /** Crea un cliente y devuelve su id. */
    private long createClient(String json) throws Exception {
        String response = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(response, "$.id").longValue();
    }

    @Test
    void createClientWithAddresses() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CLIENT_WITH_ADDRESSES))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.addresses", hasSize(2)))
                .andExpect(jsonPath("$.addresses[0].id").exists());
    }

    @Test
    void getClientById() throws Exception {
        long id = createClient(CLIENT_WITH_ADDRESSES);

        mockMvc.perform(get("/api/clients/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("juan@example.com"))
                .andExpect(jsonPath("$.addresses", hasSize(2)));
    }

    @Test
    void listAndSearchClients() throws Exception {
        createClient(CLIENT_WITH_ADDRESSES);
        createClient("""
                { "firstName": "María", "lastName": "Gómez", "email": "maria@example.com" }
                """);

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/clients").param("search", "gómez"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("María"));
    }

    @Test
    void updateClient() throws Exception {
        long id = createClient(CLIENT_WITH_ADDRESSES);

        mockMvc.perform(put("/api/clients/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "firstName": "Juan Carlos", "lastName": "Pérez", "email": "juanc@example.com" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan Carlos"))
                .andExpect(jsonPath("$.email").value("juanc@example.com"))
                // las direcciones no se tocan al actualizar el cliente
                .andExpect(jsonPath("$.addresses", hasSize(2)));
    }

    @Test
    void deleteClient() throws Exception {
        long id = createClient(CLIENT_WITH_ADDRESSES);

        mockMvc.perform(delete("/api/clients/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void clientNotFoundReturns404() throws Exception {
        mockMvc.perform(get("/api/clients/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe el cliente con id 9999"));
    }

    @Test
    void invalidClientReturns400() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "firstName": "", "lastName": "Pérez", "email": "no-es-un-email" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        createClient(CLIENT_WITH_ADDRESSES);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "firstName": "Otro", "lastName": "Cliente", "email": "JUAN@example.com" }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void manageAddressesOfAClient() throws Exception {
        long clientId = createClient("""
                { "firstName": "Ana", "lastName": "Díaz", "email": "ana@example.com" }
                """);

        // Agregar una dirección
        String response = mockMvc.perform(post("/api/clients/{clientId}/addresses", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "street": "Calle 5", "city": "La Vega", "country": "República Dominicana" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.city").value("La Vega"))
                .andReturn().getResponse().getContentAsString();
        long addressId = JsonPath.<Number>read(response, "$.id").longValue();

        // Listar
        mockMvc.perform(get("/api/clients/{clientId}/addresses", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Actualizar
        mockMvc.perform(put("/api/clients/{clientId}/addresses/{addressId}", clientId, addressId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "street": "Calle 5 #20", "city": "La Vega", "province": "La Vega",
                                  "postalCode": "41000", "country": "República Dominicana" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.street").value("Calle 5 #20"))
                .andExpect(jsonPath("$.postalCode").value("41000"));

        // Eliminar
        mockMvc.perform(delete("/api/clients/{clientId}/addresses/{addressId}", clientId, addressId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/{clientId}/addresses", clientId))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void addressOfAnotherClientReturns404() throws Exception {
        long juanId = createClient(CLIENT_WITH_ADDRESSES);
        long anaId = createClient("""
                { "firstName": "Ana", "lastName": "Díaz", "email": "ana@example.com" }
                """);
        String juan = mockMvc.perform(get("/api/clients/{id}", juanId))
                .andReturn().getResponse().getContentAsString();
        long juanAddressId = JsonPath.<Number>read(juan, "$.addresses[0].id").longValue();

        // Ana no puede ver una dirección que es de Juan
        mockMvc.perform(get("/api/clients/{clientId}/addresses/{addressId}", anaId, juanAddressId))
                .andExpect(status().isNotFound());
    }
}
