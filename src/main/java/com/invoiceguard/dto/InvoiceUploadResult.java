package com.invoiceguard.dto;

public record InvoiceUploadResult(
        String fileName,
        boolean success,
        InvoiceDTO invoice,
        String error
) {}