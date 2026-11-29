package edu.itc.shop.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.eq;   // delete this line
import static org.mockito.Mockito.eq;            // keep (it was already there)

import edu.itc.shop.config.SecurityConfig;
import edu.itc.shop.domain.Order;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.OrderService;
import edu.itc.shop.service.PlaceOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.context.TestPropertySource;

@WebMvcTest(OrderController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
@TestPropertySource(properties = {
    "shop.security.jwt-secret=test-only-secret-0123456789abcdef0123456789",
    "shop.security.seed-admin-password=test-only-admin",
    "shop.security.seed-customer-password=test-only-customer"})
class OrderControllerSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService service;

    @MockitoBean
    private ProductRepository products;

    @Test
    void anonymousRequestIsUnauthorized() throws Exception {
        mvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void customerCannotShipAnOrder() throws Exception {
        mvc.perform(post("/api/orders/1/ship"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanShipAnOrder() throws Exception {
        mvc.perform(post("/api/orders/1/ship"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void orderCustomerComesFromAuthentication() throws Exception {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(1L);
        when(service.place(eq("alice"), any(PlaceOrder.class))).thenReturn(order);

        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer":"bob","productId":2,"quantity":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().string("Location", "/api/orders/1"));

        verify(service).place("alice", new PlaceOrder(2, 1));
    }



}
