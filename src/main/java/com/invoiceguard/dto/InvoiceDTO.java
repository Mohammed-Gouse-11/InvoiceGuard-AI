package com.invoiceguard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.invoiceguard.enums.InvoiceStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceDTO {

    private Long id;

    @NotBlank(message = "Vendor name is required")
    private String vendorName;

    @NotBlank(message = "Invoice number is required")
    private String invoiceNumber;

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    @NotNull(message = "Subtotal is required")
    @DecimalMin(value = "0.0", message = "Subtotal cannot be negative")
    private BigDecimal subtotal;

    @NotNull(message = "Tax is required")
    @DecimalMin(value = "0.0", message = "Tax cannot be negative")
    private BigDecimal tax;

    @NotNull(message = "Total is required")
    @DecimalMin(value = "0.0", message = "Total cannot be negative")
    private BigDecimal total;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must contain 3 characters")
    private String currency;

    // Unique filename used for storing the physical PDF.
    private String uploadedFileName;

    // Original filename shown to the user.
    private String originalFileName;

    private InvoiceStatus status;

    @NotEmpty(message = "Invoice must contain at least one item")
    @Valid
    private List<InvoiceItemDTO> items;
}
