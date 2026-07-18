package com.kfurban.dhanam.dto;

import java.util.ArrayList;
import java.util.List;

public class ConsolidationResponse {

    private String message;

    /** One column per federation found for this branch (normally just one). */
    private List<String> columns = new ArrayList<>();

    private List<ReportRow> receiptRows = new ArrayList<>();
    private List<ReportRow> paymentRows = new ArrayList<>();

    private List<Long> receiptTotals = new ArrayList<>();
    private List<Long> paymentTotals = new ArrayList<>();

    /** Descriptive metadata for the branch's federation, best-effort (blank if not resolvable). */
    private String regionName = "";
    private String districtName = "";
    private String stateName = "";

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<String> getColumns() { return columns; }
    public void setColumns(List<String> columns) { this.columns = columns; }

    public List<ReportRow> getReceiptRows() { return receiptRows; }
    public void setReceiptRows(List<ReportRow> receiptRows) { this.receiptRows = receiptRows; }

    public List<ReportRow> getPaymentRows() { return paymentRows; }
    public void setPaymentRows(List<ReportRow> paymentRows) { this.paymentRows = paymentRows; }

    public List<Long> getReceiptTotals() { return receiptTotals; }
    public void setReceiptTotals(List<Long> receiptTotals) { this.receiptTotals = receiptTotals; }

    public List<Long> getPaymentTotals() { return paymentTotals; }
    public void setPaymentTotals(List<Long> paymentTotals) { this.paymentTotals = paymentTotals; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }
}
