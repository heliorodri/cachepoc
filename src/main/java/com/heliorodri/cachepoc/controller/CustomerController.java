package com.heliorodri.cachepoc.controller;

import com.heliorodri.cachepoc.dto.CustomerDTO;
import com.heliorodri.cachepoc.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequiredArgsConstructor
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService service;


    @PostMapping(path = "/v1/customers/{id}/sign")
    public ResponseEntity<String> sign(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.signCustomer(id));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error signing customer");
        }
    }

    @GetMapping(path = "/v1/customers")
    public ResponseEntity<String> getAll() {
        try {
            var customers = service.getAllCustomers();
            return ResponseEntity.ok(customers.toString());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error retrieving customers");
        }
    }

    @GetMapping(path = "/v1/customers/active", produces = "application/json")
    public ResponseEntity<Set<CustomerDTO>> getActiveCustomers() {
        logger.info("CONTROLLER: /v1/customers/active endpoint called");
        try {
            var customers = service.getAllActiveCustomers();
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            logger.error("CONTROLLER: Error retrieving active customers", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}