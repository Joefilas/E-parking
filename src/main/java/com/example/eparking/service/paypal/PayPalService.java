package com.example.eparking.service.paypal;

import com.paypal.orders.*;
import com.paypal.core.PayPalHttpClient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.List;

@Service
public class PayPalService {
    private final PayPalHttpClient client;

    @Autowired
    public PayPalService(PayPalHttpClient client) {
        this.client = client;
    }

    // Creates an order for the given total (GBP).
    public Order createOrder(double total, String payeeEmail) throws IOException {
        OrdersCreateRequest request = new OrdersCreateRequest()
                .requestBody(new OrderRequest()
                        .checkoutPaymentIntent("CAPTURE")
                        .purchaseUnits(List.of(
                                new PurchaseUnitRequest()
                                        .amountWithBreakdown(
                                                new AmountWithBreakdown()
                                                        .currencyCode("GBP")
                                                        .value(String.format("%.2f", total))
                                        )
                                        .payee(new Payee().email(payeeEmail))
                        ))
                );
        return client.execute(request).result();
    }


    // Captures order
    public Order captureOrder(String orderId) throws IOException {
        OrdersCaptureRequest request = new OrdersCaptureRequest(orderId);
        request.requestBody(new OrderRequest());
        return client.execute(request).result();
    }
}
