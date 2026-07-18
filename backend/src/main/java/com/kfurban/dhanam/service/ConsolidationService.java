package com.kfurban.dhanam.service;

import com.kfurban.dhanam.dto.*;
import com.kfurban.dhanam.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConsolidationService {

    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ReportRepository reportRepository;

    public ConsolidationService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public ConsolidationResponse generate(ConsolidationRequest req) {
        // Validates the date is well-formed even though it's only used as a display label now.
        LocalDate.parse(req.getReportDate(), INPUT_FORMAT);

        ReportFigures figures = reportRepository.computeFigures(
                req.getBranchNo(), req.getGroupType(), req.getMonth(), req.getExpectedAccountingYear());

        Map<String, String> receiptAccounts = new LinkedHashMap<>();
        Map<String, String> paymentAccounts = new LinkedHashMap<>();
        for (Map.Entry<String, Long> e : figures.getReceiptsByAccount().entrySet()) {
            receiptAccounts.putIfAbsent(e.getKey(), figures.getAccountNames().getOrDefault(e.getKey(), e.getKey()));
        }
        for (Map.Entry<String, Long> e : figures.getPaymentsByAccount().entrySet()) {
            paymentAccounts.putIfAbsent(e.getKey(), figures.getAccountNames().getOrDefault(e.getKey(), e.getKey()));
        }

        List<Map<String, Long>> receiptsPerColumn = java.util.Collections.singletonList(figures.getReceiptsByAccount());
        List<Map<String, Long>> paymentsPerColumn = java.util.Collections.singletonList(figures.getPaymentsByAccount());

        ConsolidationResponse res = new ConsolidationResponse();
        res.setMessage("Report generated successfully — " +
                reportTypeName(req.getReportType()) + " " + groupTypeName(req.getGroupType()) +
                " for " + branchLabel(req.getBranchCategory()));
        res.setColumns(java.util.Collections.singletonList(
                figures.getFederationName().isEmpty() ? req.getBranchNo() : figures.getFederationName()));
        res.setReceiptRows(toRows(receiptAccounts, receiptsPerColumn));
        res.setPaymentRows(toRows(paymentAccounts, paymentsPerColumn));
        res.setReceiptTotals(java.util.Collections.singletonList(figures.getReceiptTotal()));
        res.setPaymentTotals(java.util.Collections.singletonList(figures.getPaymentTotal()));
        res.setRegionName(figures.getRegionName());
        res.setDistrictName(figures.getDistrictName());
        res.setStateName(figures.getStateName());
        return res;
    }

    private List<ReportRow> toRows(Map<String, String> accounts, List<Map<String, Long>> perColumn) {
        List<ReportRow> rows = new java.util.ArrayList<>();
        for (Map.Entry<String, String> acc : accounts.entrySet()) {
            ReportRow row = new ReportRow();
            row.setAccountCode(acc.getKey());
            row.setAccountName(acc.getValue());
            for (Map<String, Long> col : perColumn) {
                row.getAmounts().add(col.getOrDefault(acc.getKey(), 0L));
            }
            rows.add(row);
        }
        return rows;
    }

    private String branchLabel(int branchCategory) {
        switch (branchCategory) {
            case 1: return "12AA";
            case 2: return "Mutuals";
            case 3: return "AOP";
            default: throw new IllegalArgumentException("Unknown branch category: " + branchCategory);
        }
    }

    private String reportTypeName(int reportType) {
        switch (reportType) {
            case 1: return "Daily";
            case 2: return "Weekly";
            case 3: return "Monthly";
            case 4: return "Annual";
            case 5: return "CFM";
            case 6: return "AREAP";
            case 7: return "HELP";
            default: throw new IllegalArgumentException("Unknown report type: " + reportType);
        }
    }

    private String groupTypeName(int groupType) {
        switch (groupType) {
            case 1: return "Regular Groups";
            case 2: return "Defunct Groups";
            case 3: return "All Groups";
            default: throw new IllegalArgumentException("Unknown group type: " + groupType);
        }
    }
}
