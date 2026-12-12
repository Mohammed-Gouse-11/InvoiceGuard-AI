package com.invoiceguard.dto;

import java.util.List;

import org.springframework.stereotype.Component;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceItem;

@Component
public class InvoiceMapper {

    // Entity to DTO
    public InvoiceDTO toDTO(Invoice invoice) {

        InvoiceDTO dto = new InvoiceDTO();

        dto.setId(invoice.getId());
        dto.setVendorName(invoice.getVendorName());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setInvoiceDate(invoice.getInvoiceDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setTax(invoice.getTax());
        dto.setTotal(invoice.getTotal());
        dto.setCurrency(invoice.getCurrency());
        dto.setUploadedFileName(invoice.getUploadedFileName());
        dto.setOriginalFileName(invoice.getOriginalFileName());
        dto.setStatus(invoice.getStatus());

        List<InvoiceItemDTO> items = invoice.getItems()
                .stream()
                .map(this::itemToDTO)
                .toList();

        dto.setItems(items);

        return dto;
    }

    // DTO to Entity
    public Invoice toEntity(InvoiceDTO dto) {

        Invoice invoice = new Invoice();

        invoice.setVendorName(dto.getVendorName());
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setInvoiceDate(dto.getInvoiceDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setSubtotal(dto.getSubtotal());
        invoice.setTax(dto.getTax());
        invoice.setTotal(dto.getTotal());
        invoice.setCurrency(dto.getCurrency());
        invoice.setUploadedFileName(dto.getUploadedFileName());
        invoice.setOriginalFileName(dto.getOriginalFileName());

        if (dto.getItems() != null) {

            List<InvoiceItem> items = dto.getItems()
                    .stream()
                    .map(this::itemToEntity)
                    .toList();

            items.forEach(item -> item.setInvoice(invoice));

            invoice.setItems(items);
        }

        return invoice;
    }

    // InvoiceItem Entity to DTO
    private InvoiceItemDTO itemToDTO(InvoiceItem item) {

        InvoiceItemDTO dto = new InvoiceItemDTO();

        dto.setId(item.getId());
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotal(item.getTotal());

        return dto;
    }

    // InvoiceItem DTO to Entity
    private InvoiceItem itemToEntity(InvoiceItemDTO dto) {

        InvoiceItem item = new InvoiceItem();

        item.setDescription(dto.getDescription());
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());
        item.setTotal(dto.getTotal());

        return item;
    }
}
