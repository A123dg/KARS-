package com.example.BusCompany.repository;

import com.example.BusCompany.entity.Surcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurchargeRepository extends JpaRepository<Surcharge, String> {

    List<Surcharge> findByInvoice_InvoiceId(String invoiceId);

    void deleteBySurchargeId(String surchargeId);


}
