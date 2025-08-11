package com.example.BusCompany.service;

import com.example.BusCompany.entity.Invoice;
import com.example.BusCompany.entity.Surcharge;
import com.example.BusCompany.repository.InvoiceRepository;
import com.example.BusCompany.repository.SurchargeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SurchargeService {
    private final SurchargeRepository surchargeRepository;
    private final InvoiceRepository invoiceRepository;

    public Surcharge createSurcharge(String invoiceId, BigDecimal amount, String reason) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        Surcharge surcharge = new Surcharge();
        surcharge.setInvoice(invoice);
        surcharge.setAmount(amount);
        surcharge.setDescription(reason);
        return surchargeRepository.save(surcharge);
    }

    public List<Surcharge> getSurchargesByInvoiceId(String invoiceId) {
        return surchargeRepository.findByInvoice_InvoiceId(invoiceId);
    }

    public void deleteSurcharge(String surchargeId) {
        surchargeRepository.deleteBySurchargeId(surchargeId);
    }
}
