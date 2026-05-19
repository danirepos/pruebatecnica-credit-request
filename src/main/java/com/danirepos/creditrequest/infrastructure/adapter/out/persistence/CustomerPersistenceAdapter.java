package com.danirepos.creditrequest.infrastructure.adapter.out.persistence;

import com.danirepos.creditrequest.domain.model.Customer;
import com.danirepos.creditrequest.domain.port.out.CustomerRepository;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.mapper.JpaRecordMapper;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CustomerPersistenceAdapter implements CustomerRepository {

    private final CustomerJpaRepository repository;
    private final JpaRecordMapper mapper;

    public CustomerPersistenceAdapter(CustomerJpaRepository repository, JpaRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Customer save(Customer customer) {
        return mapper.toDomain(repository.save(mapper.toEntity(customer)));
    }

    @Override
    public Optional<Customer> findByRfc(String rfc) {
        return repository.findByRfcIgnoreCase(rfc).map(mapper::toDomain);
    }
}
