package com.invoiceguard.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.invoiceguard.dto.InvoiceDTO;
import com.invoiceguard.dto.InvoiceMapper;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.repository.InvoiceRepository;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private InvoiceMapper invoiceMapper;

    @InjectMocks
    private InvoiceService invoiceService;

    // TEST 1: Get invoice by ID
    @Test
    void getInvoiceById_shouldReturnInvoice() {

        Invoice invoice = new Invoice();
        InvoiceDTO expectedDTO = new InvoiceDTO();

        when(invoiceRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(invoice));

        when(invoiceMapper.toDTO(invoice))
                .thenReturn(expectedDTO);

        InvoiceDTO result = invoiceService.getInvoiceById(1L);

        assertNotNull(result);
        assertSame(expectedDTO, result);

        verify(invoiceRepository).findByIdWithItems(1L);
        verify(invoiceMapper).toDTO(invoice);
    }

    // TEST 2: Invoice not found
    @Test
    void getInvoiceById_shouldThrowExceptionWhenNotFound() {

        when(invoiceRepository.findByIdWithItems(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> invoiceService.getInvoiceById(99L)
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    // TEST 3: Get all invoices
    @Test
    void getAllInvoices_shouldReturnInvoiceList() {

        Invoice invoice = new Invoice();
        InvoiceDTO invoiceDTO = new InvoiceDTO();

        when(invoiceRepository.findAllWithItems())
                .thenReturn(List.of(invoice));

        when(invoiceMapper.toDTO(invoice))
                .thenReturn(invoiceDTO);

        List<InvoiceDTO> result = invoiceService.getAllInvoices();

        assertEquals(1, result.size());
        assertSame(invoiceDTO, result.get(0));

        verify(invoiceRepository).findAllWithItems();
    }

    @Test
    void saveInvoice_shouldReturnSavedInvoice() {

        InvoiceDTO inputDTO = new InvoiceDTO();
        Invoice invoice = new Invoice();
        Invoice savedInvoice = new Invoice();
        InvoiceDTO expectedDTO = new InvoiceDTO();

        when(invoiceMapper.toEntity(inputDTO))
                .thenReturn(invoice);

        when(invoiceRepository.save(invoice))
                .thenReturn(savedInvoice);

        when(invoiceMapper.toDTO(savedInvoice))
                .thenReturn(expectedDTO);

        InvoiceDTO result = invoiceService.saveInvoice(inputDTO);

        assertNotNull(result);
        assertSame(expectedDTO, result);

        verify(invoiceRepository).save(invoice);
        verify(invoiceMapper).toDTO(savedInvoice);
    }

    @Test
    void getInvoiceById_shouldReturnInvoiceDTO() {

        Long invoiceId = 1L;

        Invoice invoice = new Invoice();
        InvoiceDTO expectedDTO = new InvoiceDTO();

        when(invoiceRepository.findByIdWithItems(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(invoiceMapper.toDTO(invoice))
                .thenReturn(expectedDTO);

        InvoiceDTO result = invoiceService.getInvoiceById(invoiceId);

        assertNotNull(result);
        assertSame(expectedDTO, result);

        verify(invoiceRepository).findByIdWithItems(invoiceId);
        verify(invoiceMapper).toDTO(invoice);
    }

    @Test
    void getInvoiceById_shouldThrow404WhenInvoiceNotFound() {

        Long invoiceId = 999L;

        when(invoiceRepository.findByIdWithItems(invoiceId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> invoiceService.getInvoiceById(invoiceId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(invoiceRepository).findByIdWithItems(invoiceId);

        verify(invoiceMapper, never()).toDTO(any());
    }

    @Test
    void deleteInvoice_shouldDeleteInvoiceSuccessfully() {

        Long invoiceId = 1L;

        Invoice invoice = new Invoice();

        when(invoiceRepository.findByIdWithItems(invoiceId))
                .thenReturn(Optional.of(invoice));

        invoiceService.deleteInvoice(invoiceId);

        verify(invoiceRepository).findByIdWithItems(invoiceId);
        verify(invoiceRepository).delete(invoice);
    }

    @Test
    void deleteInvoice_shouldThrow404WhenInvoiceNotFound() {

        Long invoiceId = 999L;

        when(invoiceRepository.findByIdWithItems(invoiceId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> invoiceService.deleteInvoice(invoiceId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(invoiceRepository).findByIdWithItems(invoiceId);
        verify(invoiceRepository, never()).delete(any(Invoice.class));
    }

    @Test
    void updateInvoice_shouldUpdateSuccessfully() {

        Long id = 1L;

        Invoice existing = new Invoice();
        existing.setVendorName("Old Vendor");
        existing.setInvoiceNumber("OLD-001");

        InvoiceDTO input = new InvoiceDTO();

        Invoice updated = new Invoice();
        updated.setVendorName("TechNova Solutions");
        updated.setInvoiceNumber("NEW-001");
        updated.setItems(new ArrayList<>());

        InvoiceDTO expected = new InvoiceDTO();

        when(invoiceRepository.findByIdWithItems(id))
                .thenReturn(Optional.of(existing));

        when(invoiceMapper.toEntity(input)).thenReturn(updated);

        when(invoiceMapper.toDTO(existing)).thenReturn(expected);

        InvoiceDTO result = invoiceService.updateInvoice(id, input);

        assertNotNull(result);
        assertEquals("TechNova Solutions", existing.getVendorName());
        assertEquals("NEW-001", existing.getInvoiceNumber());

        verify(invoiceRepository).findByIdWithItems(id);
        verify(invoiceMapper).toDTO(existing);
    }

    @Test
    void updateInvoice_shouldThrow404WhenNotFound() {

        when(invoiceRepository.findByIdWithItems(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> invoiceService.updateInvoice(999L, new InvoiceDTO())
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(invoiceMapper, never()).toEntity(any());
    }

    @Test
    void searchInvoices_shouldReturnMatchingInvoices() {

        Invoice invoice = new Invoice();
        InvoiceDTO dto = new InvoiceDTO();

        Page<Invoice> invoicePage =
                new PageImpl<>(List.of(invoice));

        when(invoiceRepository.findAll(
                ArgumentMatchers.<Specification<Invoice>>any(),
                any(Pageable.class)))
                .thenReturn(invoicePage);

        when(invoiceMapper.toDTO(invoice)).thenReturn(dto);

        Page<InvoiceDTO> result = invoiceService.searchInvoices(
                "TechNova",
                null,
                null,
                null,
                null,
                0,
                10,
                "invoiceDate",
                "DESC"
        );

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void searchInvoices_shouldReturnEmptyPage() {

        when(invoiceRepository.findAll(
                ArgumentMatchers.<Specification<Invoice>>any(),
                any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<InvoiceDTO> result = invoiceService.searchInvoices(
                "Unknown Vendor",
                null,
                null,
                null,
                null,
                0,
                10,
                "invoiceDate",
                "DESC"
        );

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void searchInvoices_shouldRejectInvalidPageNumber() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> invoiceService.searchInvoices(
                        null, null, null, null, null,
                        -1, 10, "invoiceDate", "DESC"
                )
        );

        assertEquals(400, exception.getStatusCode().value());

        verify(invoiceRepository, never()).findAll(
                ArgumentMatchers.<Specification<Invoice>>any(),
                any(Pageable.class)
        );
    }
}