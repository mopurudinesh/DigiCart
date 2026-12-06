package com.digicart.admin.service;

import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.admin.dto.AdminDtos.PageResult;
import com.digicart.admin.dto.AdminDtos.PaymentAdminView;
import com.digicart.admin.repository.AdminPaymentAttemptRepository;

@Service
public class AdminPaymentService {
    private static final Set<String> STATUSES = Set.of("PENDING", "SUCCESS", "FAILED", "CANCELLED", "RECONCILIATION_REQUIRED");
    private final AdminPaymentAttemptRepository attempts;

    public AdminPaymentService(AdminPaymentAttemptRepository attempts) { this.attempts = attempts; }

    @Transactional(readOnly = true)
    public PageResult<PaymentAdminView> list(int page, int size, String search, String requestedStatus) {
        String status = requestedStatus == null || requestedStatus.isBlank() ? "" : requestedStatus.trim().toUpperCase(Locale.ROOT);
        if (!status.isEmpty() && !STATUSES.contains(status))
            throw new AdminProblem(HttpStatus.BAD_REQUEST, "INVALID_PAYMENT_FILTER", "Choose a valid payment status filter.");
        String query = search == null ? "" : search.trim().substring(0, Math.min(100, search.trim().length()));
        var result = attempts.search(query, status, PageRequest.of(Math.max(0,page), Math.min(100,Math.max(1,size)),
                Sort.by(Sort.Direction.DESC,"createdAt").and(Sort.by(Sort.Direction.DESC,"id"))));
        var mapped = result.getContent().stream().map(attempt -> {
            var order = attempt.getOrder(); var customer = order.getUser();
            return new PaymentAdminView(attempt.getId(), order.getId(),
                    (customer.getFirstName()+" "+customer.getLastName()).trim(), customer.getEmail(), attempt.getProvider(),
                    attempt.getStatus(), safe(attempt.getProviderOrderId()), safe(attempt.getProviderPaymentId()),
                    attempt.getAmount(), attempt.getCurrency(), attempt.getCreatedAt(), attempt.getReconciledAt());
        }).toList();
        return new PageResult<>(mapped,result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages());
    }

    private static String safe(String value) { return value == null || value.isBlank() ? null : value; }
}
