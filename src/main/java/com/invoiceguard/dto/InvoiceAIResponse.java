package com.invoiceguard.dto;

import java.util.Map;

public record InvoiceAIResponse(
        Long invoiceId,
        String originalFileName,
        Map<String, Object> extractedInvoice) {
}