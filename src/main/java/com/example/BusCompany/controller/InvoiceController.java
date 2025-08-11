package com.example.BusCompany.controller;

import com.example.BusCompany.dto.request.InvoiceRequest;
import com.example.BusCompany.dto.response.InvoiceResponse;
import com.example.BusCompany.entity.User;
import com.example.BusCompany.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/invoice")
public class InvoiceController {
    private final InvoiceService invoiceService;
    @PostMapping("/create")
    public ResponseEntity<InvoiceResponse> createInvoice(@RequestBody InvoiceRequest request,
                                          @AuthenticationPrincipal User user)  {
        InvoiceResponse response = invoiceService.createInvoice(request, user.getPhone());
        return ResponseEntity.ok(response);
    }
    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable("invoiceId") String invoiceId,
                                                      @AuthenticationPrincipal User user) {
        InvoiceResponse invoice = invoiceService.getInvoiceById(invoiceId,user.getPhone());
        return ResponseEntity.ok(invoice);
    }
}
