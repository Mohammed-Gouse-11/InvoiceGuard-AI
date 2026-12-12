package com.invoiceguard.dto;

import com.invoiceguard.enums.InvoiceStatus;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusUpdateDTO {

    @NotNull(message = "Invoice status is required")
    private InvoiceStatus status;
}