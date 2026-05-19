package com.danirepos.creditrequest.infrastructure.adapter.out.persistence;

import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventRepository;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.mapper.JpaRecordMapper;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository.CreditRequestEventJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class CreditRequestEventPersistenceAdapter implements CreditRequestEventRepository {

    private final CreditRequestEventJpaRepository repository;
    private final JpaRecordMapper mapper;

    public CreditRequestEventPersistenceAdapter(CreditRequestEventJpaRepository repository, JpaRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public CreditRequestEvent save(CreditRequestEvent event) {
        return mapper.toDomain(repository.save(mapper.toEntity(event)));
    }

    @Override
    public List<CreditRequestEvent> findByRequestId(UUID requestId) {
        return repository.findByRequestIdOrderByOccurredAtDesc(requestId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
