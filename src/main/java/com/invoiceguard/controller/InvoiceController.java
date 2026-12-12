package com.invoiceguard.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.invoiceguard.dto.InvoiceAIResponse;
import com.invoiceguard.dto.InvoiceDTO;
import com.invoiceguard.dto.InvoiceUploadResult;
import com.invoiceguard.dto.PdfTextResponse;
import com.invoiceguard.dto.StatusUpdateDTO;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.service.GeminiInvoiceService;
import com.invoiceguard.service.InvoicePdfTextService;
import com.invoiceguard.service.InvoiceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfTextService invoicePdfTextService;
    private final GeminiInvoiceService geminiInvoiceService;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoicePdfTextService invoicePdfTextService,
            GeminiInvoiceService geminiInvoiceService) {
        this.invoiceService = invoiceService;
        this.invoicePdfTextService = invoicePdfTextService;
        this.geminiInvoiceService = geminiInvoiceService;
    }

    // CREATE INVOICE
    @PostMapping
    public ResponseEntity<InvoiceDTO> createInvoice(@Valid @RequestBody InvoiceDTO invoiceDTO) {
        return ResponseEntity.status(201).body(invoiceService.saveInvoice(invoiceDTO));
    }

    // UPLOAD INVOICE PDF
    @PostMapping(value = "/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InvoiceDTO> uploadInvoicePdf(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(invoiceService.uploadInvoicePdf(id, file));
    }

    // EXTRACT SELECTABLE TEXT FROM AN UPLOADED PDF
    @GetMapping("/{id}/extract-text")
    public ResponseEntity<PdfTextResponse> extractInvoicePdfText(@PathVariable Long id) {
        return ResponseEntity.ok(invoicePdfTextService.extractText(id));
    }

    // GET ALL INVOICES
    @GetMapping
    public ResponseEntity<List<InvoiceDTO>> getAllInvoices() {
        return ResponseEntity.ok(invoiceService.getAllInvoices());
    }

    // GET INVOICE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDTO> getInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }

    // UPDATE INVOICE
    @PutMapping("/{id}")
    public ResponseEntity<InvoiceDTO> updateInvoice(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceDTO invoiceDTO) {
        return ResponseEntity.ok(invoiceService.updateInvoice(id, invoiceDTO));
    }

    // DELETE INVOICE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }

    // UPDATE INVOICE STATUS
    @PatchMapping("/{id}/status")
    public ResponseEntity<InvoiceDTO> updateInvoiceStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateDTO statusUpdateDTO) {
        return ResponseEntity.ok(
                invoiceService.updateInvoiceStatus(id, statusUpdateDTO.getStatus()));
    }

    // SEARCH, FILTER, PAGINATION AND SORTING
    @GetMapping("/search")
    public ResponseEntity<Page<InvoiceDTO>> searchInvoices(
            @RequestParam(required = false) String vendorName,
            @RequestParam(required = false) String invoiceNumber,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "invoiceDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        return ResponseEntity.ok(invoiceService.searchInvoices(
                vendorName, invoiceNumber, status, startDate, endDate,
                page, size, sortBy, direction));
    }

    @PostMapping("/{id}/ai-extract")
    public ResponseEntity<InvoiceDTO> extractInvoiceWithAI(
            @PathVariable Long id) {

        InvoiceAIResponse response =
                geminiInvoiceService.extractInvoice(id);

        return ResponseEntity.ok(
                invoiceService.getInvoiceById(response.invoiceId()));
    }

	// UPLOAD PDF, EXTRACT USING AI AND CREATE INVOICE
	@PostMapping(value = "/upload-and-extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<InvoiceDTO> uploadAndExtractInvoice(@RequestParam("file") MultipartFile file) {

		InvoiceDTO invoice = invoiceService.uploadAndExtractInvoice(file);

		return ResponseEntity.status(201).body(invoice);
	}

	// UPLOAD MULTIPLE PDFS AND EXTRACT INVOICE DETAILS
	@PostMapping(
	        value = "/upload-multiple",
	        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
	)
	public ResponseEntity<List<InvoiceUploadResult>> uploadMultipleInvoices(
	        @RequestParam("files") List<MultipartFile> files) {

	    List<InvoiceUploadResult> results =
	            invoiceService.uploadMultipleInvoices(files);

	    return ResponseEntity.status(201).body(results);
	}

}
