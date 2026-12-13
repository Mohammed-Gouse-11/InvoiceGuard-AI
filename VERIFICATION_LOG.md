# InvoiceGuard – Verification Log

## 1. Purpose

This log records the invoice-processing checks shown in the InvoiceGuard demo. Six sample PDF invoices were selected and processed in one upload session. The purpose was to observe PDF processing, AI-extracted invoice references, potential-duplicate flags, and the detail view.

> **Evidence note:** This log records what was visible in the demo recording. It does not claim that every extracted field was independently compared against every original PDF. Where source-document verification was not shown, that limitation is stated.

## 2. Test set and observed results

| # | Sample PDF | What was checked | Result visible in the application |
|---|---|---|---|
| 1 | `Bluewave_Technologies_Invoice_BW-2027-105.pdf` | Compare the filename reference with the extracted invoice reference; inspect duplicate flag | Processed successfully. The result displayed invoice reference `BW-2026-105` and `POTENTIAL_DUPLICATE`. The filename/reference difference is a review item and should be checked against the source PDF. |
| 2 | `Bluewave_Technologies_Invoice_BW-2026-105.pdf` | Check extraction for a second Bluewave invoice and duplicate flag | Processed successfully. The result displayed `BW-2026-105` and `POTENTIAL_DUPLICATE`. |
| 3 | `03_Cedar_Office_Invoice_CO-7782.pdf` | Check extraction for another supplier and duplicate flag | Processed successfully. The result displayed `CO-7782` and `POTENTIAL_DUPLICATE`. |
| 4 | `02_Northstar_Duplicate_NS-2026-041.pdf` | Check a sample explicitly labelled as a duplicate | Processed successfully. The result displayed `NS-2026-041` and `POTENTIAL_DUPLICATE`. |
| 5 | `01_Northstar_Invoice_NS-2026-041.pdf` | Compare the matching Northstar invoice reference | Processed successfully. The result displayed `NS-2026-041` and `POTENTIAL_DUPLICATE`. |
| 6 | `InvoiceGuard_Sample_Invoice.pdf` | Inspect extracted financial summary and line items | Processed successfully and flagged `POTENTIAL_DUPLICATE`. The detail view showed subtotal ₹12,000, tax ₹2,160, and total ₹14,160. |

## 3. What needed attention / what could be wrong

### A. Filename and extracted reference did not match

For `Bluewave_Technologies_Invoice_BW-2027-105.pdf`, the processing result displayed invoice reference `BW-2026-105`. A filename is not authoritative evidence of the invoice number, so this is not automatically an AI error. It is a discrepancy that a reviewer should resolve by checking the invoice number printed inside the original PDF.

### B. Potential duplicate is a review signal, not a confirmed duplicate

All six processing results in the demo displayed `POTENTIAL_DUPLICATE`. This is useful for bringing records to a reviewer's attention, but it does not prove that all six are true duplicates. In particular, invoices from different suppliers or with different invoice references should be checked against the supplier, invoice number, date, and amount before confirming a duplicate.

### C. Extraction accuracy needs source-level checking

The demo shows successful processing and extracted values, but it does not show a field-by-field comparison of all six PDFs against their original contents. Therefore, this log does not claim 100% extraction accuracy or invent specific AI mistakes that were not verified.

## 4. How the results were checked

The following checks were visible or performed during the demo:

1. Confirmed that six PDF files were selected and that six processing-result entries appeared.
2. Read the invoice references shown in the processing results and compared them with the references in the filenames where visible.
3. Noted the Bluewave filename/reference discrepancy for manual inspection.
4. Opened the InvoiceGuard sample invoice detail view.
5. Checked the displayed financial arithmetic:
   - Software development services: quantity 2 × ₹5,000 = ₹10,000.
   - Technical support: quantity 1 × ₹2,000 = ₹2,000.
   - Subtotal: ₹10,000 + ₹2,000 = ₹12,000.
   - Tax: ₹2,160.
   - Total: ₹12,000 + ₹2,160 = ₹14,160.
6. Observed that the application marked extracted invoices for human review rather than automatic approval.

**Limitation:** The arithmetic check confirms that the displayed line items add up to the displayed subtotal and total. It does not independently prove that the values match the source PDF. A complete accuracy audit would compare each extracted field with the original invoice document.

## 5. Outcome

The demo verified that InvoiceGuard could process six sample PDFs, display extracted invoice references, flag potential duplicates, and present invoice financial details for review. It also surfaced review cases: a filename/reference discrepancy and duplicate flags that require human confirmation.

## 6. Follow-up improvements

- Compare extracted supplier, invoice number, date, currency, tax, subtotal, total, and line items against each source PDF.
- Record any incorrect, missing, or uncertain fields per invoice.
- Review duplicate matches using supplier identity, invoice number, date, and amount; distinguish potential matches from confirmed duplicates.
- Add more deliberately difficult test documents, such as low-quality scans, rotated pages, missing fields, and multi-page invoices.

---

**Test evidence:** InvoiceGuard demo recording, showing the six-file selection, six processing results, and the InvoiceGuard sample invoice detail view.
