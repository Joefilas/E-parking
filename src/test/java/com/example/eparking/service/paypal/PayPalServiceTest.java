package com.example.eparking.service.paypal;

import com.paypal.core.PayPalHttpClient;
import com.paypal.http.HttpResponse;
import com.paypal.orders.Order;
import com.paypal.orders.OrdersCaptureRequest;
import com.paypal.orders.OrdersCreateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class PayPalServiceTest {

    @Mock
    private PayPalHttpClient client;

    @Mock
    private HttpResponse<Order> response;

    @InjectMocks
    private PayPalService payPalService;

    @Test
    void createOrder_shouldReturnOrder_whenClientExecutesSuccessfully() throws IOException {
        Order mockOrder = new Order();
        when(response.result()).thenReturn(mockOrder);
        when(client.execute(any(OrdersCreateRequest.class))).thenReturn(response);

        Order result = payPalService.createOrder(12.99, "merchant@example.com");

        assertNotNull(result);
        verify(client).execute(any(OrdersCreateRequest.class));
    }

    @Test
    void captureOrder_shouldReturnOrder_whenClientExecutesSuccessfully() throws IOException {
        Order mockOrder = new Order();
        when(response.result()).thenReturn(mockOrder);
        when(client.execute(any(OrdersCaptureRequest.class))).thenReturn(response);

        Order result = payPalService.captureOrder("ORDER123");

        assertNotNull(result);
        verify(client).execute(any(OrdersCaptureRequest.class));
    }
}
