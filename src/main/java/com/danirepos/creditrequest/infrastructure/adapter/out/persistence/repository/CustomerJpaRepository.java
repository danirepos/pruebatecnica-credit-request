package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository;

import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CustomerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, UUID> {
    Optional<CustomerJpaEntity> findByRfcIgnoreCase(String rfc);
}
