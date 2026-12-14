package com.vitalis.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitalis.demo.repository.AccountPayableRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.flyway.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:accounts_payable;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "logging.file.name=target/accounts-payable-test.log"
})
@AutoConfigureMockMvc
@WithMockUser(username = "operador", roles = "ADMIN")
class AccountPayableControllerTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired AccountPayableRepository accounts;

    @AfterEach
    void clearAccounts() {
        accounts.deleteAll();
    }

    @Test
    void registersAndListsAnAccountThenPersistsItsPayment() throws Exception {
        String body = http.perform(post("/accounts-payable").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":" Energia ","amount":150.35,"purchaseDate":"2026-11-01","dueDate":"2026-11-12"}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Energia"))
                .andExpect(jsonPath("$.category").value("PURCHASE"))
                .andExpect(jsonPath("$.amount").value(150.35))
                .andExpect(jsonPath("$.paidDate").isEmpty())
                .andReturn().getResponse().getContentAsString();
        String id = json.readTree(body).path("id").asText();

        http.perform(get("/accounts-payable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].purchaseDate").value("2026-11-01"))
                .andExpect(jsonPath("$.content[0].dueDate").value("2026-11-12"))
                .andExpect(jsonPath("$.content[0].paidDate").isEmpty());

        http.perform(put("/accounts-payable/{id}/payment", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"paidDate":"2026-11-10","paymentDescription":" Pix "}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paidDate").value("2026-11-10"))
                .andExpect(jsonPath("$.paymentDescription").value("Pix"));

        http.perform(put("/accounts-payable/{id}/payment", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"paidDate":"2026-11-11"}
                                """))
                .andExpect(status().isBadRequest());

        http.perform(get("/accounts-payable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].paidDate").value("2026-11-10"))
                .andExpect(jsonPath("$.content[0].paymentDescription").value("Pix"));
    }

    @Test
    void separatesCategoriesAndTotalsAllOpenAccountsAcrossPages() throws Exception {
        String purchase = register("PURCHASE", " Distribuidora ", "125.25");
        register("PURCHASE", "Outra distribuidora", "24.75");
        String fixedCost = register("FIXED_COST", "Energia", "300.10");

        http.perform(get("/accounts-payable").param("category", "PURCHASE").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].category").value("PURCHASE"));
        http.perform(get("/accounts-payable").param("category", "FIXED_COST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(fixedCost))
                .andExpect(jsonPath("$.content[0].supplier").value("Energia"));
        assertTotal("PURCHASE", 150.00);
        assertTotal("FIXED_COST", 300.10);

        http.perform(put("/accounts-payable/{id}/payment", purchase)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"paidDate":"2026-11-10","paymentDescription":"Pix"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supplier").value("Distribuidora"));
        assertTotal("PURCHASE", 24.75);
        assertTotal("FIXED_COST", 300.10);

        http.perform(put("/accounts-payable/{id}/payment", fixedCost)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"paidDate":"2026-11-11"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paidDate").value("2026-11-11"));
        assertTotal("FIXED_COST", 0);
    }

    private String register(String category, String supplier, String amount) throws Exception {
        String body = http.perform(post("/accounts-payable").contentType(MediaType.APPLICATION_JSON).content("""
                {"supplier":"%s","category":"%s","amount":%s,"purchaseDate":"2026-11-01","dueDate":"2026-11-12"}
                """.formatted(supplier, category, amount)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.supplier").value(supplier.strip()))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).path("id").asText();
    }

    private void assertTotal(String category, double amount) throws Exception {
        http.perform(get("/accounts-payable/open-total").param("category", category))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(amount));
    }

    @Test
    void rejectsZeroValue() throws Exception {
        http.perform(post("/accounts-payable").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Energia","amount":0,"purchaseDate":"2026-11-01","dueDate":"2026-11-12"}
                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].field").value("amount"));
    }
}
