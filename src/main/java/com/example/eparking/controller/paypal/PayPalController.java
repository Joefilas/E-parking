package com.example.eparking.controller.paypal;

import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.repository.parking.CarParkRepository;
import com.example.eparking.service.paypal.PayPalService;
import com.paypal.orders.Order;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/paypal")
public class PayPalController {
    private final PayPalService payPalService;
    private final CarParkRepository carParkRepository;

    @Autowired
    public PayPalController(PayPalService payPalService, CarParkRepository carParkRepository) {
        this.payPalService = payPalService;
        this.carParkRepository = carParkRepository;
    }

    @PostMapping("/create-order")
    public Map<String, String> createOrder(@RequestParam double total, @RequestParam Long carParkId) {

        CarPark carPark = carParkRepository.findById(carParkId).get();
        String payeeEmail = carPark.getPaypalEmail();

        try {
            Order order = payPalService.createOrder(total, payeeEmail);
            return Collections.singletonMap("orderID", order.id());
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Error creating PayPal order", e);
        }
    }

    @PostMapping("/capture-order")
    public Map<String, String> captureOrder(@RequestParam String orderID) {
        try {
            Order order = payPalService.captureOrder(orderID);
            if ("COMPLETED".equals(order.status())) {
                return Collections.singletonMap("status", "COMPLETED");
            }
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to capture order");
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Error capturing PayPal order", e);
        }
    }
}
