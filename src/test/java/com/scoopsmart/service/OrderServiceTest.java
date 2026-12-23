package com.scoopsmart.service;

import com.scoopsmart.dto.OrderRequest;
import com.scoopsmart.exception.ApiException;
import com.scoopsmart.model.CustomerOrder;
import com.scoopsmart.repository.OrderRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private final OrderRepository repository = mock(OrderRepository.class);
    private final OrderService service = new OrderService(repository, new FlavourService(), mock(NotificationService.class));

    @Test
    void totalUsesServerPrices() {
        when(repository.save(any(CustomerOrder.class))).thenAnswer(call -> call.getArgument(0));

        assertEquals(180, service.place("a@b.com", request("Vanilla", 2)).total());
    }

    @Test
    void unknownFlavourIsRejected() {
        assertThrows(ApiException.class, () -> service.place("a@b.com", request("Nope", 1)));
        verifyNoInteractions(repository);
    }

    private static OrderRequest request(String flavour, int quantity) {
        return new OrderRequest("A", "9999999999", "Street", Map.of(flavour, quantity));
    }
}
