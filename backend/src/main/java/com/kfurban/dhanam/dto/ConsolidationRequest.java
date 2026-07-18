package com.kfurban.dhanam.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

public class ConsolidationRequest {

    @NotBlank
    @Pattern(regexp = "^\\d{2}-\\d{2}-\\d{4}$", message = "reportDate must be dd-mm-yyyy")
    private String reportDate;

    @NotNull
    private Integer month;

    @NotNull
    private Integer branchCategory;

    @NotBlank
    private String branchNo;

    @NotNull
    private Integer reportType;

    @NotNull
    private Integer groupType;

    @NotBlank
    private String expectedAccountingYear;

    public String getReportDate() { return reportDate; }
    public void setReportDate(String reportDate) { this.reportDate = reportDate; }

    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    public Integer getBranchCategory() { return branchCategory; }
    public void setBranchCategory(Integer branchCategory) { this.branchCategory = branchCategory; }

    public String getBranchNo() { return branchNo; }
    public void setBranchNo(String branchNo) { this.branchNo = branchNo; }

    public Integer getReportType() { return reportType; }
    public void setReportType(Integer reportType) { this.reportType = reportType; }

    public Integer getGroupType() { return groupType; }
    public void setGroupType(Integer groupType) { this.groupType = groupType; }

    public String getExpectedAccountingYear() { return expectedAccountingYear; }
    public void setExpectedAccountingYear(String expectedAccountingYear) { this.expectedAccountingYear = expectedAccountingYear; }
}