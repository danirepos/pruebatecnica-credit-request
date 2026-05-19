package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.IdempotencyRecord;

import java.util.Optional;

public interface IdempotencyRecordRepository {
    Optional<IdempotencyRecord> findByKey(String key);

    IdempotencyRecord save(IdempotencyRecord record);
}
