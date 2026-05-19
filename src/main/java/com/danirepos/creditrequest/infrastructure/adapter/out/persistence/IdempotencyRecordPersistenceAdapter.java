package com.danirepos.creditrequest.infrastructure.adapter.out.persistence;

import com.danirepos.creditrequest.domain.model.IdempotencyRecord;
import com.danirepos.creditrequest.domain.port.out.IdempotencyRecordRepository;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.mapper.JpaRecordMapper;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository.IdempotencyRecordJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class IdempotencyRecordPersistenceAdapter implements IdempotencyRecordRepository {

    private final IdempotencyRecordJpaRepository repository;
    private final JpaRecordMapper mapper;

    public IdempotencyRecordPersistenceAdapter(IdempotencyRecordJpaRepository repository, JpaRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<IdempotencyRecord> findByKey(String key) {
        return repository.findById(key).map(mapper::toDomain);
    }

    @Override
    public IdempotencyRecord save(IdempotencyRecord record) {
        return mapper.toDomain(repository.save(mapper.toEntity(record)));
    }
}
