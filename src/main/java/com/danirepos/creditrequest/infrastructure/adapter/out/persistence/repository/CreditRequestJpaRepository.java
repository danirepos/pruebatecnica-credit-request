package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository;

import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CreditRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface CreditRequestJpaRepository
        extends JpaRepository<CreditRequestJpaEntity, UUID>, JpaSpecificationExecutor<CreditRequestJpaEntity> {
}
