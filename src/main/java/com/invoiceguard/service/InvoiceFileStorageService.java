package com.invoiceguard.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InvoiceFileStorageService {

    private final Path uploadDirectory;

    public InvoiceFileStorageService(
            @Value("${invoiceguard.upload-dir:uploads/invoices}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    /**
     * Returns a safe display name, stripping any client-supplied directory path.
     */
    public String getSafeOriginalFilename(MultipartFile file) {
        if (file == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a PDF file to upload");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Original PDF filename is missing");
        }

        String normalized = originalFilename.replace('\\', '/');
        String safeName = normalized.substring(normalized.lastIndexOf('/') + 1);

        if (safeName.isBlank() || !safeName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
        }

        return safeName;
    }

    /**
     * Stores the file under a generated UUID name to avoid collisions and path traversal.
     * Returns the generated storage filename, not the original display name.
     */
    public String storePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a PDF file to upload");
        }

        getSafeOriginalFilename(file);

        try (InputStream input = file.getInputStream()) {
            byte[] signature = input.readNBytes(5);
            if (signature.length != 5
                    || !new String(signature, StandardCharsets.US_ASCII).equals("%PDF-")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "The uploaded file is not a valid PDF");
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unable to read the uploaded file");
        }

        String storedFilename = UUID.randomUUID() + ".pdf";
        Path destination = uploadDirectory.resolve(storedFilename).normalize();

        if (!destination.getParent().equals(uploadDirectory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid file name");
        }

        try {
            Files.createDirectories(uploadDirectory);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination);
            }
            return storedFilename;
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the uploaded PDF");
        }
    }
}
