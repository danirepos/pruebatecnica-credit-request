package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository;

import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CreditRequestEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CreditRequestEventJpaRepository extends JpaRepository<CreditRequestEventJpaEntity, Long> {
    List<CreditRequestEventJpaEntity> findByRequestIdOrderByOccurredAtDesc(UUID requestId);
}
