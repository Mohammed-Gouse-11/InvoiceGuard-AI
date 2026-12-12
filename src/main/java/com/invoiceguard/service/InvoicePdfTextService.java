package com.invoiceguard.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.invoiceguard.dto.PdfTextResponse;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.repository.InvoiceRepository;

@Service
public class InvoicePdfTextService {

    private final InvoiceRepository invoiceRepository;
    private final Path uploadDirectory;

    public InvoicePdfTextService(
            InvoiceRepository invoiceRepository,
            @Value("${invoiceguard.upload-dir:uploads/invoices}") String uploadDirectory) {
        this.invoiceRepository = invoiceRepository;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public PdfTextResponse extractText(Long invoiceId) {

        Invoice invoice = invoiceRepository.findByIdWithItems(invoiceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));

        String storedFilename = invoice.getUploadedFileName();

        if (storedFilename == null || storedFilename.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No PDF has been uploaded for this invoice");
        }

        // Resolve only a filename inside the configured upload folder.
        Path pdfPath = uploadDirectory.resolve(storedFilename).normalize();

        if (!pdfPath.startsWith(uploadDirectory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid stored PDF path");
        }

        if (!Files.isRegularFile(pdfPath)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Uploaded PDF file could not be found");
        }

        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {

            PDFTextStripper stripper = new PDFTextStripper();
            String extractedText = stripper.getText(document);

            if (extractedText == null || extractedText.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "No selectable text was found. This PDF may be scanned; OCR is required.");
            }

            return new PdfTextResponse(
                    invoice.getId(),
                    invoice.getOriginalFileName(),
                    storedFilename,
                    document.getNumberOfPages(),
                    extractedText.trim());

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The uploaded PDF could not be read");
        }
    }

    public PdfTextResponse extractTextFromFile(
            String storedFilename,
            String originalFilename) {

        if (storedFilename == null || storedFilename.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stored PDF filename is required");
        }

        Path pdfPath = uploadDirectory
                .resolve(storedFilename)
                .normalize();

        // Prevent access outside the upload directory
        if (!pdfPath.startsWith(uploadDirectory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid PDF path");
        }

        if (!Files.isRegularFile(pdfPath)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Uploaded PDF could not be found");
        }

        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {

            PDFTextStripper stripper = new PDFTextStripper();

            String extractedText = stripper.getText(document);

            if (extractedText == null || extractedText.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "No selectable text found. OCR is required.");
            }

            return new PdfTextResponse(
                    null,
                    originalFilename,
                    storedFilename,
                    document.getNumberOfPages(),
                    extractedText.trim());

        } catch (ResponseStatusException ex) {
            throw ex;

        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The uploaded PDF could not be read");
        }
    }
}
