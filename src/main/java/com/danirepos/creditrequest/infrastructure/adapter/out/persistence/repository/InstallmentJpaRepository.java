package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository;

import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.InstallmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InstallmentJpaRepository extends JpaRepository<InstallmentJpaEntity, Long> {
    List<InstallmentJpaEntity> findByRequestIdOrderByInstallmentNoAsc(UUID requestId);

    boolean existsByRequestId(UUID requestId);
}
