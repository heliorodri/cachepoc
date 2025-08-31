package com.heliorodri.cachepoc.service;

import com.heliorodri.cachepoc.repository.CustomerRepository;
import com.heliorodri.cachepoc.domain.Customer;
import com.heliorodri.cachepoc.dto.CustomerDTO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository repository;
    private final CacheManager cacheManager;

    //method to test cache implementation
    public String signCustomer(Long id) {
        var activeCustomers = repository.findAllActiveCustomers();

        var isCustomerActive = activeCustomers.stream()
                .anyMatch(customer -> customer.getId().equals(id));


        if (!isCustomerActive) {
            var checkActiveAgain = repository.findActiveCustomerById(id);

            if (checkActiveAgain.isPresent()) {
                var cache = cacheManager.getCache("activeCustomersCache");
                if (cache != null) {
                    activeCustomers.add(checkActiveAgain.get());
                    cache.put("activeCustomers", activeCustomers);
                }

            } else {
                throw new IllegalStateException("Customer not found or inactive");
            }
        }

        logger.info("Customer with ID {} signed successfully", id);
        return "Customer signed successfully";
    }

    public List<CustomerDTO> getAllCustomers() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public Set<CustomerDTO> getAllActiveCustomers() {
        logger.info("🚀 SERVICE: getAllActiveCustomers() called at {}", java.time.LocalDateTime.now());
        long startTime = System.currentTimeMillis();

        Set<CustomerDTO> customers = repository.findAllActiveCustomers().stream()
                .map(this::toDTO)
                .collect(Collectors.toSet());

        long endTime = System.currentTimeMillis();
        logger.info("⏱️ SERVICE: getAllActiveCustomers() completed in {}ms, returned {} customers",
                (endTime - startTime), customers.size());

        return customers;
    }

    private CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(
                customer.getId(),
                customer.getEmail(),
                customer.getName(),
                customer.isActive()
        );
    }
}
