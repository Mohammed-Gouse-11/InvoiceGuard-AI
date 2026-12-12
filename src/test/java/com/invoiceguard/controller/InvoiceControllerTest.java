package com.invoiceguard.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.server.ResponseStatusException;
import com.invoiceguard.dto.InvoiceDTO;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.exception.GlobalExceptionHandler;
import com.invoiceguard.service.InvoiceService;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class InvoiceControllerTest {

    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private InvoiceController invoiceController;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(invoiceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    private InvoiceDTO sampleInvoice() {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setId(1L);
        dto.setVendorName("TechNova Solutions");
        dto.setInvoiceNumber("TN-2026-001");
        dto.setInvoiceDate(LocalDate.of(2026, 12, 1));
        dto.setDueDate(LocalDate.of(2026, 12, 31));
        dto.setSubtotal(new BigDecimal("1000.00"));
        dto.setTax(new BigDecimal("180.00"));
        dto.setTotal(new BigDecimal("1180.00"));
        dto.setCurrency("INR");
        dto.setUploadedFileName("invoice.pdf");
        dto.setStatus(InvoiceStatus.PENDING_REVIEW);
        return dto;
    }

    private String validInvoiceJson() {
        return """
                {
                  "vendorName": "TechNova Solutions",
                  "invoiceNumber": "TN-2026-001",
                  "invoiceDate": "2026-12-01",
                  "dueDate": "2026-12-31",
                  "subtotal": 1000.00,
                  "tax": 180.00,
                  "total": 1180.00,
                  "currency": "INR",
                  "uploadedFileName": "invoice.pdf",
                  "items": [
                    {
                      "description": "Development services",
                      "quantity": 2,
                      "unitPrice": 500.00,
                      "total": 1000.00
                 }
                ]
              }
              """;
  }

  @Test
  void createInvoice_shouldReturn201Created() throws Exception {
      when(invoiceService.saveInvoice(any(InvoiceDTO.class))).thenReturn(sampleInvoice());

      mockMvc.perform(post("/api/invoices")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(validInvoiceJson()))
              .andExpect(status().isCreated())
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.vendorName").value("TechNova Solutions"))
              .andExpect(jsonPath("$.status").value("PENDING_REVIEW"));

      verify(invoiceService).saveInvoice(any(InvoiceDTO.class));
  }
  @Test
  void createInvoice_shouldReturn400ForInvalidRequestBody() throws Exception {
      String invalidJson = """
              {"vendorName":"","invoiceNumber":"","currency":"IN","items":[]}
              """;

      mockMvc.perform(post("/api/invoices")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(invalidJson))
              .andExpect(status().isBadRequest());

      verifyNoInteractions(invoiceService);
  }

  @Test
  void getAllInvoices_shouldReturn200AndInvoiceList() throws Exception {
      when(invoiceService.getAllInvoices()).thenReturn(List.of(sampleInvoice()));

      mockMvc.perform(get("/api/invoices"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$[0].id").value(1))
              .andExpect(jsonPath("$[0].vendorName").value("TechNova Solutions"));

      verify(invoiceService).getAllInvoices();
  }
  @Test
  void getInvoiceById_shouldReturn200WhenInvoiceExists() throws Exception {
      when(invoiceService.getInvoiceById(1L)).thenReturn(sampleInvoice());

      mockMvc.perform(get("/api/invoices/1"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.invoiceNumber").value("TN-2026-001"));

      verify(invoiceService).getInvoiceById(1L);
  }

  @Test
  void getInvoiceById_shouldReturn404WhenInvoiceDoesNotExist() throws Exception {
      when(invoiceService.getInvoiceById(999L))
              .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));

      mockMvc.perform(get("/api/invoices/999"))
              .andExpect(status().isNotFound());

      verify(invoiceService).getInvoiceById(999L);
  }

  @Test
  void updateInvoice_shouldReturn200WhenUpdateSucceeds() throws Exception {
      InvoiceDTO updated = sampleInvoice();
      updated.setVendorName("Updated Vendor");
      when(invoiceService.updateInvoice(eq(1L), any(InvoiceDTO.class))).thenReturn(updated);

      mockMvc.perform(put("/api/invoices/1")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(validInvoiceJson()))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.vendorName").value("Updated Vendor"));

      verify(invoiceService).updateInvoice(eq(1L), any(InvoiceDTO.class));
  }

  @Test
  void deleteInvoice_shouldReturn204WhenDeleteSucceeds() throws Exception {
      mockMvc.perform(delete("/api/invoices/1"))
              .andExpect(status().isNoContent())
              .andExpect(content().string(""));

      verify(invoiceService).deleteInvoice(1L);
  }

  @Test
  void updateInvoiceStatus_shouldReturn200WhenStatusUpdateSucceeds() throws Exception {
      InvoiceDTO updated = sampleInvoice();
      updated.setStatus(InvoiceStatus.NEEDS_REVIEW);
      when(invoiceService.updateInvoiceStatus(1L, InvoiceStatus.NEEDS_REVIEW)).thenReturn(updated);

      mockMvc.perform(patch("/api/invoices/1/status")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content("{\"status\":\"NEEDS_REVIEW\"}"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.status").value("NEEDS_REVIEW"));

      verify(invoiceService).updateInvoiceStatus(1L, InvoiceStatus.NEEDS_REVIEW);
  }

  @Test
  void updateInvoiceStatus_shouldReturn400ForInvalidTransition() throws Exception {
      when(invoiceService.updateInvoiceStatus(1L, InvoiceStatus.REJECTED))
              .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status transition"));

      mockMvc.perform(patch("/api/invoices/1/status")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content("{\"status\":\"REJECTED\"}"))
              .andExpect(status().isBadRequest());

      verify(invoiceService).updateInvoiceStatus(1L, InvoiceStatus.REJECTED);
  }

  @Test
  void updateInvoiceStatus_shouldReturn400WhenStatusIsMissing() throws Exception {
      mockMvc.perform(patch("/api/invoices/1/status")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content("{}"))
              .andExpect(status().isBadRequest());

      verifyNoInteractions(invoiceService);
  }

  @Test
  void searchInvoices_shouldReturn200WithPagedResults() throws Exception {

      Page<InvoiceDTO> page = new PageImpl<>(
                List.of(sampleInvoice()),
                PageRequest.of(0, 10),
                1
        );

      when(invoiceService.searchInvoices(
              eq("TechNova"), isNull(), isNull(), isNull(), isNull(),
              eq(0), eq(10), eq("invoiceDate"), eq("DESC")))
              .thenReturn(page);

      mockMvc.perform(get("/api/invoices/search")
              .param("vendorName", "TechNova"))
              .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
              .andExpect(status().isOk());
  }

  @Test
  void searchInvoices_shouldReturn400WhenDateParameterIsInvalid() throws Exception {
      mockMvc.perform(get("/api/invoices/search").param("startDate", "not-a-date"))
              .andExpect(status().isBadRequest());

      verifyNoInteractions(invoiceService);
  }
}
