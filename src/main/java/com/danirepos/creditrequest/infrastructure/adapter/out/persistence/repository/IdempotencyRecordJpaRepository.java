package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository;

import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.IdempotencyRecordJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyRecordJpaRepository extends JpaRepository<IdempotencyRecordJpaEntity, String> {
}
