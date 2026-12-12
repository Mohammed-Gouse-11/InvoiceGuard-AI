package com.invoiceguard.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.invoiceguard.entity.Invoice;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.invoiceguard.enums.InvoiceStatus;


public interface InvoiceRepository extends
JpaRepository<Invoice, Long>,
JpaSpecificationExecutor<Invoice> {

	@Query("SELECT DISTINCT i FROM Invoice i LEFT JOIN FETCH i.items")
	List<Invoice> findAllWithItems();

	@Query("SELECT DISTINCT i FROM Invoice i LEFT JOIN FETCH i.items WHERE i.id = :id")
	Optional<Invoice> findByIdWithItems(@Param("id") Long id);

	@Query(
		    value = """
		        SELECT i FROM Invoice i
		        WHERE (:vendorName = '' OR
		               LOWER(i.vendorName) LIKE LOWER(CONCAT('%', :vendorName, '%')))
		        AND (:invoiceNumber = '' OR
		             LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :invoiceNumber, '%')))
		        AND (:status IS NULL OR i.status = :status)
		        AND (:startDate IS NULL OR i.invoiceDate >= :startDate)
		        AND (:endDate IS NULL OR i.invoiceDate <= :endDate)
		        """,
		    countQuery = """
		        SELECT COUNT(i) FROM Invoice i
		        WHERE (:vendorName = '' OR
		               LOWER(i.vendorName) LIKE LOWER(CONCAT('%', :vendorName, '%')))
		        AND (:invoiceNumber = '' OR
		             LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :invoiceNumber, '%')))
		        AND (:status IS NULL OR i.status = :status)
		        AND (:startDate IS NULL OR i.invoiceDate >= :startDate)
		        AND (:endDate IS NULL OR i.invoiceDate <= :endDate)
		        """
		)
		Page<Invoice> searchInvoices(
		        @Param("vendorName") String vendorName,
		        @Param("invoiceNumber") String invoiceNumber,
		        @Param("status") InvoiceStatus status,
		        @Param("startDate") LocalDate startDate,
		        @Param("endDate") LocalDate endDate,
		        Pageable pageable
		);

	boolean existsByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(
	        String vendorName,
	        String invoiceNumber
	);
}