package edu.itc.shop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import edu.itc.shop.domain.Order;
import edu.itc.shop.repository.OrderRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class OrderServiceSecurityTest {

    @Autowired
    private OrderService service;

    @MockitoBean
    private OrderRepository orders;

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceReadsHerOwnHistory() {
        List<Order> history = List.of(new Order("alice", 2, 1));
        when(orders.findByCustomer("alice")).thenReturn(history);

        assertSame(history, service.history("alice"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCannotReadBobsHistory() {
        assertThrows(AccessDeniedException.class, () -> service.history("bob"));
        verifyNoInteractions(orders);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminReadsBobsHistory() {
        List<Order> history = List.of(new Order("bob", 2, 1));
        when(orders.findByCustomer("bob")).thenReturn(history);

        assertSame(history, service.history("bob"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCannotShipAnOrder() {
        assertThrows(AccessDeniedException.class, () -> service.ship(1));
        verifyNoInteractions(orders);
    }

    @Test
    void unauthenticatedUserCannotReadHistory() {
        assertThrows(
                AuthenticationCredentialsNotFoundException.class,
                () -> service.history("alice"));
        verifyNoInteractions(orders);
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCanPlaceHerOwnOrder() {
        when(orders.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order placed = service.place("alice", new PlaceOrder(2, 1));

        assertEquals("alice", placed.getCustomer());
        assertEquals(Order.Status.NEW, placed.getStatus());
        verify(orders).save(any(Order.class));
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCannotPlaceAnOrderForBob() {
        assertThrows(
                AccessDeniedException.class,
                () -> service.place("bob", new PlaceOrder(2, 1)));
        verifyNoInteractions(orders);
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCanReadHerOwnOrder() {
        Order order = new Order("alice", 2, 1);
        when(orders.findById(1L)).thenReturn(Optional.of(order));

        assertSame(order, service.get(1L));
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCannotReadBobsOrder() {
        when(orders.findById(1L)).thenReturn(Optional.of(new Order("bob", 2, 1)));

        assertThrows(AccessDeniedException.class, () -> service.get(1L));
    }

    @Test
    @WithMockUser(username = "alice", roles = "CUSTOMER")
    void aliceCannotListAllOrders() {
        assertThrows(AccessDeniedException.class, () -> service.all());
        verifyNoInteractions(orders);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanListAllOrders() {
        List<Order> allOrders = List.of(new Order("alice", 2, 1));
        when(orders.findAll()).thenReturn(allOrders);

        assertSame(allOrders, service.all());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanShipAnOrder() {
        Order order = new Order("alice", 2, 1);
        when(orders.findById(1L)).thenReturn(Optional.of(order));

        service.ship(1L);

        assertEquals(Order.Status.SHIPPED, order.getStatus());
    }
}
