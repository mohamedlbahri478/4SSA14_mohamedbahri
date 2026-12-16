package tn.esprit.gestionproduits.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
class ProduitRestControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void crudCompletSurApi() throws Exception {
        mvc.perform(post("/api/produits").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Stylo\",\"categorie\":\"Bureau\",\"prix\":1.5,\"quantite\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Stylo"));

        mvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categorie").value("Bureau"));

        mvc.perform(get("/api/produits/9999")).andExpect(status().isNotFound());

        mvc.perform(post("/api/produits").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"prix\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void endpointPrometheusDisponible() throws Exception {
        mvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("produits_crees_total")));
    }
}
