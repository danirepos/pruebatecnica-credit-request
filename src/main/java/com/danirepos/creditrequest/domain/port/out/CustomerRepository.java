package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.Customer;

import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);

    Optional<Customer> findByRfc(String rfc);
}
