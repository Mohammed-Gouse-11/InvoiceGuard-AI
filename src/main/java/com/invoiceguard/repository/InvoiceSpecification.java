package com.invoiceguard.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.enums.InvoiceStatus;

import jakarta.persistence.criteria.Predicate;

public class InvoiceSpecification {

    public static Specification<Invoice> searchInvoices(
            String vendorName,
            String invoiceNumber,
            InvoiceStatus status,
            LocalDate startDate,
            LocalDate endDate) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Search by vendor name
            if (vendorName != null && !vendorName.isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("vendorName")),
                        "%" + vendorName.toLowerCase() + "%"
                    )
                );
            }

            // Search by invoice number
            if (invoiceNumber != null && !invoiceNumber.isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("invoiceNumber")),
                        "%" + invoiceNumber.toLowerCase() + "%"
                    )
                );
            }

            // Filter by invoice status
            if (status != null) {
                predicates.add(
                    criteriaBuilder.equal(root.get("status"), status)
                );
            }

            // Filter by start date
            if (startDate != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("invoiceDate"), startDate
                    )
                );
            }

            // Filter by end date
            if (endDate != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(
                        root.get("invoiceDate"), endDate
                    )
                );
            }

            return criteriaBuilder.and(
                predicates.toArray(new Predicate[0])
            );
        };
    }
}