package com.danirepos.creditrequest.infrastructure.adapter.in.web;

import com.danirepos.creditrequest.domain.model.CreditRequestFilters;
import com.danirepos.creditrequest.domain.model.RequestStatus;
import com.danirepos.creditrequest.domain.model.PageCriteria;
import com.danirepos.creditrequest.domain.port.in.UpdateCreditRequestStatusUseCase;
import com.danirepos.creditrequest.domain.port.in.RegisterCreditRequestUseCase;
import com.danirepos.creditrequest.domain.port.in.FindCreditRequestUseCase;
import com.danirepos.creditrequest.domain.port.in.ListCreditRequestEventsUseCase;
import com.danirepos.creditrequest.domain.port.in.SearchCreditRequestsUseCase;
import com.danirepos.creditrequest.domain.port.in.ListInstallmentsUseCase;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.StatusChangePayload;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestSubmission;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestEventResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.PaymentScheduleItemResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.PageResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.mapper.HttpContractMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping({"/api/v1/credit-requests", "/api/v1/credit-applications"})
public class CreditRequestController {

    private final RegisterCreditRequestUseCase createUseCase;
    private final FindCreditRequestUseCase getUseCase;
    private final SearchCreditRequestsUseCase listUseCase;
    private final UpdateCreditRequestStatusUseCase changeStatusUseCase;
    private final ListCreditRequestEventsUseCase listEventsUseCase;
    private final ListInstallmentsUseCase listInstallmentsUseCase;
    private final HttpContractMapper mapper;

    public CreditRequestController(
            RegisterCreditRequestUseCase createUseCase,
            FindCreditRequestUseCase getUseCase,
            SearchCreditRequestsUseCase listUseCase,
            UpdateCreditRequestStatusUseCase changeStatusUseCase,
            ListCreditRequestEventsUseCase listEventsUseCase,
            ListInstallmentsUseCase listInstallmentsUseCase,
            HttpContractMapper mapper
    ) {
        this.createUseCase = createUseCase;
        this.getUseCase = getUseCase;
        this.listUseCase = listUseCase;
        this.changeStatusUseCase = changeStatusUseCase;
        this.listEventsUseCase = listEventsUseCase;
        this.listInstallmentsUseCase = listInstallmentsUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CreditRequestResponse> create(
            @Valid @RequestBody CreditRequestSubmission request,
            @RequestHeader(value = "Idempotency-Key", required = false)
            @Size(max = 120, message = "Idempotency-Key must be at most 120 characters")
            String idempotencyKey
    ) {
        var result = createUseCase.register(mapper.toCommand(request), idempotencyKey);
        CreditRequestResponse response = mapper.toResponse(result.creditRequest());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(result.creditRequest().id())
                .toUri();

        if (result.idempotentReplay()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public CreditRequestResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(getUseCase.getById(id));
    }

    @GetMapping
    public PageResponse<CreditRequestResponse> list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) String customerRfc,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return mapper.toResponse(listUseCase.list(
                new CreditRequestFilters(status, customerRfc, minAmount, maxAmount),
                new PageCriteria(page, size)
        ));
    }

    @PatchMapping("/{id}/status")
    public CreditRequestResponse changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusChangePayload request
    ) {
        return mapper.toResponse(changeStatusUseCase.changeStatus(id, mapper.toCommand(request)));
    }

    @GetMapping("/{id}/events")
    public List<CreditRequestEventResponse> listEvents(@PathVariable UUID id) {
        return listEventsUseCase.listEvents(id).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}/installments")
    public List<PaymentScheduleItemResponse> listInstallments(@PathVariable UUID id) {
        return listInstallmentsUseCase.listInstallments(id).stream().map(mapper::toResponse).toList();
    }
}
