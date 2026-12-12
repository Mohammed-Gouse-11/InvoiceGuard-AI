package com.invoiceguard.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import com.invoiceguard.dto.InvoiceDTO;
import com.invoiceguard.dto.InvoiceItemDTO;
import com.invoiceguard.dto.InvoiceMapper;
import com.invoiceguard.dto.InvoiceUploadResult;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceItem;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.repository.InvoiceRepository;
import com.invoiceguard.repository.InvoiceSpecification;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.invoiceguard.dto.PdfTextResponse;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;
    private final InvoiceFileStorageService fileStorageService;

    private final InvoicePdfTextService pdfTextService;
    private final GeminiInvoiceService geminiInvoiceService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoiceMapper invoiceMapper,
            InvoiceFileStorageService fileStorageService,
            InvoicePdfTextService pdfTextService,
            GeminiInvoiceService geminiInvoiceService) {

        this.invoiceRepository = invoiceRepository;
        this.invoiceMapper = invoiceMapper;
        this.fileStorageService = fileStorageService;
        this.pdfTextService = pdfTextService;
        this.geminiInvoiceService = geminiInvoiceService;
    }

    // CREATE
    @Transactional
    public InvoiceDTO saveInvoice(InvoiceDTO invoiceDTO) {

        Invoice invoice = invoiceMapper.toEntity(invoiceDTO);

        if (invoice.getItems() != null) {
            invoice.getItems().forEach(item -> item.setInvoice(invoice));
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return invoiceMapper.toDTO(savedInvoice);
    }

    // UPLOAD INVOICE PDF
    @Transactional
    public InvoiceDTO uploadInvoicePdf(Long invoiceId, MultipartFile file) {

        Invoice invoice = invoiceRepository.findByIdWithItems(invoiceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        String originalFilename = fileStorageService.getSafeOriginalFilename(file);
        String storedFilename = fileStorageService.storePdf(file);
        invoice.setUploadedFileName(storedFilename);
        invoice.setOriginalFileName(originalFilename);
        invoiceRepository.save(invoice);

        return invoiceMapper.toDTO(invoice);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<InvoiceDTO> getAllInvoices() {

        return invoiceRepository.findAllWithItems()
                .stream()
                .map(invoiceMapper::toDTO)
                .toList();
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public InvoiceDTO getInvoiceById(Long id) {

        Invoice invoice = invoiceRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        return invoiceMapper.toDTO(invoice);
    }

    // UPDATE
    @Transactional
    public InvoiceDTO updateInvoice(Long id, InvoiceDTO invoiceDTO) {

        Invoice existingInvoice = invoiceRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        Invoice updatedInvoice = invoiceMapper.toEntity(invoiceDTO);

        existingInvoice.setVendorName(updatedInvoice.getVendorName());
        existingInvoice.setInvoiceNumber(updatedInvoice.getInvoiceNumber());
        existingInvoice.setInvoiceDate(updatedInvoice.getInvoiceDate());
        existingInvoice.setDueDate(updatedInvoice.getDueDate());
        existingInvoice.setSubtotal(updatedInvoice.getSubtotal());
        existingInvoice.setTax(updatedInvoice.getTax());
        existingInvoice.setTotal(updatedInvoice.getTotal());
        existingInvoice.setCurrency(updatedInvoice.getCurrency());
        existingInvoice.setUploadedFileName(updatedInvoice.getUploadedFileName());
        existingInvoice.setOriginalFileName(updatedInvoice.getOriginalFileName());

        // Replace invoice items
        if (updatedInvoice.getItems() != null) {

            existingInvoice.getItems().clear();

            for (InvoiceItem item : updatedInvoice.getItems()) {
                item.setInvoice(existingInvoice);
                existingInvoice.getItems().add(item);
            }
        }

        return invoiceMapper.toDTO(existingInvoice);
    }

    // DELETE
    @Transactional
    public void deleteInvoice(Long id) {

        Invoice invoice = invoiceRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        invoiceRepository.delete(invoice);
    }

 // UPDATE INVOICE STATUS
    @Transactional
    public InvoiceDTO updateInvoiceStatus(Long id, InvoiceStatus newStatus) {

        Invoice invoice = invoiceRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        InvoiceStatus currentStatus = invoice.getStatus();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change invoice status from "
                            + currentStatus + " to " + newStatus);
        }

        invoice.setStatus(newStatus);

        return invoiceMapper.toDTO(invoice);
    }


    // VALIDATE STATUS TRANSITION
    private boolean isValidStatusTransition(
            InvoiceStatus currentStatus,
            InvoiceStatus newStatus) {

        if (currentStatus == null || newStatus == null) {
            return false;
        }

        return switch (currentStatus) {

            case PENDING_REVIEW ->
                    newStatus == InvoiceStatus.NEEDS_REVIEW;

            case NEEDS_REVIEW ->
                    newStatus == InvoiceStatus.POTENTIAL_DUPLICATE ||
                    newStatus == InvoiceStatus.APPROVED ||
                    newStatus == InvoiceStatus.REJECTED;

            case POTENTIAL_DUPLICATE ->
                    newStatus == InvoiceStatus.NEEDS_REVIEW;

            case APPROVED, REJECTED -> false;
        };
    }

 // SEARCH, FILTER, PAGINATION AND SORTING
    @Transactional(readOnly = true)
    public Page<InvoiceDTO> searchInvoices(
            String vendorName,
            String invoiceNumber,
            InvoiceStatus status,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size,
            String sortBy,
            String direction) {

            // Validate page number
            if (page < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Page number cannot be negative"
                );
            }

            // Validate page size
            if (size < 1 || size > 100) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Page size must be between 1 and 100"
                );
            }

            // Validate sorting fields
            Set<String> allowedSortFields = Set.of(
                    "id",
                    "vendorName",
                    "invoiceNumber",
                    "invoiceDate",
                    "dueDate",
                    "total",
                    "status"
            );

            if (!allowedSortFields.contains(sortBy)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid sorting field: " + sortBy
                );
            }

            // Validate sorting direction
            if (!direction.equalsIgnoreCase("ASC")
                    && !direction.equalsIgnoreCase("DESC")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Sorting direction must be ASC or DESC"
                );
            }

            // Validate date range
            if (startDate != null && endDate != null
                    && startDate.isAfter(endDate)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Start date cannot be after end date"
                );
            }

        Sort sort = direction.equalsIgnoreCase("DESC")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Invoice> invoices = invoiceRepository.findAll(
                InvoiceSpecification.searchInvoices(
                        vendorName,
                        invoiceNumber,
                        status,
                        startDate,
                        endDate
                ),
                pageable
        );

        return invoices.map(invoiceMapper::toDTO);
    }

    @Transactional
    public InvoiceDTO updateInvoiceFromAI(Long id, InvoiceDTO aiDTO) {

        Invoice invoice = invoiceRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        // Prevent AI from modifying finalized invoices
        if (invoice.getStatus() == InvoiceStatus.APPROVED
                || invoice.getStatus() == InvoiceStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot update a finalized invoice using AI");
        }

        // Update invoice information
        invoice.setVendorName(aiDTO.getVendorName());
        invoice.setInvoiceNumber(aiDTO.getInvoiceNumber());
        invoice.setInvoiceDate(aiDTO.getInvoiceDate());
        invoice.setDueDate(aiDTO.getDueDate());
        invoice.setSubtotal(aiDTO.getSubtotal());
        invoice.setTax(aiDTO.getTax());
        invoice.setTotal(aiDTO.getTotal());
        invoice.setCurrency(aiDTO.getCurrency());

        // Replace invoice items
        invoice.getItems().clear();

        if (aiDTO.getItems() != null) {

            for (InvoiceItemDTO itemDTO : aiDTO.getItems()) {

                InvoiceItem item = new InvoiceItem();

                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.setTotal(itemDTO.getTotal());

                item.setInvoice(invoice);

                invoice.getItems().add(item);
            }
        }

        // Preserve uploaded filenames and current review status
        return invoiceMapper.toDTO(invoice);
    }

 // UPLOAD PDF, EXTRACT DATA USING AI AND SAVE INVOICE
    public InvoiceDTO uploadAndExtractInvoice(MultipartFile file) {

        // Step 1: Get original filename
        String originalFilename =
                fileStorageService.getSafeOriginalFilename(file);

        // Step 2: Store PDF in uploads folder
        String storedFilename =
                fileStorageService.storePdf(file);

        // Step 3: Extract text directly from stored PDF
        PdfTextResponse pdf =
                pdfTextService.extractTextFromFile(
                        storedFilename,
                        originalFilename);

        // Step 4: Extract invoice details using Gemini
        InvoiceDTO invoiceDTO =
                geminiInvoiceService.extractInvoiceFromPdf(pdf);

        // Step 5: Convert DTO into Entity
        Invoice invoice = invoiceMapper.toEntity(invoiceDTO);

        // Step 6: Attach PDF filenames
        invoice.setUploadedFileName(storedFilename);
        invoice.setOriginalFileName(originalFilename);

     // STEP 7: CHECK FOR DUPLICATE INVOICE
        boolean isDuplicate =
                invoiceRepository.existsByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(
                        invoice.getVendorName(),
                        invoice.getInvoiceNumber()
                );

        // Assign status based on duplicate detection
        if (isDuplicate) {

            invoice.setStatus(InvoiceStatus.POTENTIAL_DUPLICATE);

        } else {

            invoice.setStatus(InvoiceStatus.PENDING_REVIEW);
        }

        // Step 8: Establish relationship with invoice items
        if (invoice.getItems() != null) {
            invoice.getItems().forEach(item -> item.setInvoice(invoice));
        }

        // Step 9: Save invoice and its items in PostgreSQL
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // Step 10: Return saved invoice as DTO
        return invoiceMapper.toDTO(savedInvoice);
    }

 // UPLOAD AND PROCESS MULTIPLE INVOICES
    public List<InvoiceUploadResult> uploadMultipleInvoices(
            List<MultipartFile> files) {

        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please upload at least one PDF file");
        }

        List<InvoiceUploadResult> results = new ArrayList<>();

        for (MultipartFile file : files) {

            String fileName = file.getOriginalFilename();

            try {

                // Process each PDF using existing single-upload method
                InvoiceDTO invoice = uploadAndExtractInvoice(file);

                results.add(new InvoiceUploadResult(
                        fileName,
                        true,
                        invoice,
                        null
                ));

            } catch (Exception ex) {

                String errorMessage = ex instanceof ResponseStatusException
                        ? ((ResponseStatusException) ex).getReason()
                        : "Unable to process this invoice";

                results.add(new InvoiceUploadResult(
                        fileName,
                        false,
                        null,
                        errorMessage
                ));
            }
        }

        return results;
    }
}