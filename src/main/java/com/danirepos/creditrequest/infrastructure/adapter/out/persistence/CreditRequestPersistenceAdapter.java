package com.danirepos.creditrequest.infrastructure.adapter.out.persistence;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestFilters;
import com.danirepos.creditrequest.domain.model.PageCriteria;
import com.danirepos.creditrequest.domain.model.PagedResult;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CreditRequestJpaEntity;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.mapper.JpaRecordMapper;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.repository.CreditRequestJpaRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CreditRequestPersistenceAdapter implements CreditRequestRepository {

    private final CreditRequestJpaRepository repository;
    private final JpaRecordMapper mapper;

    public CreditRequestPersistenceAdapter(CreditRequestJpaRepository repository, JpaRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public CreditRequest save(CreditRequest creditRequest) {
        return mapper.toDomain(repository.save(mapper.toEntity(creditRequest)));
    }

    @Override
    public Optional<CreditRequest> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public PagedResult<CreditRequest> findAll(CreditRequestFilters filters, PageCriteria pageCriteria) {
        var page = repository.findAll(
                byFilters(filters),
                PageRequest.of(pageCriteria.page(), pageCriteria.size(), Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return new PagedResult<>(
                page.getContent().stream().map(mapper::toDomain).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize()
        );
    }

    private Specification<CreditRequestJpaEntity> byFilters(CreditRequestFilters filters) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filters != null) {
                if (filters.status() != null) {
                    predicates.add(criteriaBuilder.equal(root.get("status"), filters.status()));
                }
                if (filters.customerRfc() != null && !filters.customerRfc().isBlank()) {
                    predicates.add(criteriaBuilder.equal(
                            criteriaBuilder.upper(root.get("customerRfc")),
                            filters.customerRfc().trim().toUpperCase()
                    ));
                }
                if (filters.minAmount() != null) {
                    predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("requestedAmount"), filters.minAmount()));
                }
                if (filters.maxAmount() != null) {
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("requestedAmount"), filters.maxAmount()));
                }
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
