package com.invoiceguard.dto;

public record PdfTextResponse(
        Long invoiceId,
        String originalFileName,
        String uploadedFileName,
        int pageCount,
        String extractedText) {
}
