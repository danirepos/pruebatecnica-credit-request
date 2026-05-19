package com.danirepos.creditrequest.infrastructure.adapter.out.persistence;

import com.danirepos.creditrequest.domain.model.Installment;
import com.danirepos.creditrequest.domain.port.out.InstallmentRepository;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.mapper.JpaRecordMapper;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository.InstallmentJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class InstallmentPersistenceAdapter implements InstallmentRepository {

    private final InstallmentJpaRepository repository;
    private final JpaRecordMapper mapper;

    public InstallmentPersistenceAdapter(InstallmentJpaRepository repository, JpaRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Installment> saveAll(List<Installment> installments) {
        return repository.saveAll(installments.stream().map(mapper::toEntity).toList())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Installment> findByRequestId(UUID requestId) {
        return repository.findByRequestIdOrderByInstallmentNoAsc(requestId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByRequestId(UUID requestId) {
        return repository.existsByRequestId(requestId);
    }
}
