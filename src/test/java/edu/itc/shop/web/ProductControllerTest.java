package edu.itc.shop.web;

import edu.itc.shop.domain.Product;
import edu.itc.shop.service.ProductService;
import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvcTester;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @MockitoBean
    ProductService service;

    @org.junit.jupiter.api.Test
    @WithMockUser
    void listReturnsProducts() {
        when(service.findAll()).willReturn(java.util.List.of(
            new edu.itc.shop.domain.ProductDto(1L, "KB-01", "Mechanical Keyboard", 4990, 5)));

        assertThat(mvc.get().uri("/api/products"))
            .hasStatusOk()
            .hasContentType(java.media.MediaType.APPLICATION_JSON)
            .bodyJson().extractingPath("$[0].name").isEqualTo("Mechanical Keyboard");
    }
}