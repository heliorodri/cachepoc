package com.heliorodri.cachepoc.repository;

import com.heliorodri.cachepoc.domain.Customer;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT c FROM Customer c WHERE c.active = true")
    @Cacheable(value = "activeCustomersCache", key = "'allActiveCustomers'")
    Set<Customer> findAllActiveCustomers();

    @Query("SELECT c FROM Customer c WHERE c.active = true and c.id = :id")
    Optional<Customer> findActiveCustomerById(Long id);
}
