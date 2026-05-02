package com.courier.service;

import com.courier.dto.AddEmployeeRequest;
import com.courier.model.Courier;
import com.courier.model.Employee;
import com.courier.repository.CourierRepository;
import com.courier.repository.EmployeeRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AdminService {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private CourierRepository  courierRepository;
    @Autowired private AuthService        authService;

    public Employee addEmployee(AddEmployeeRequest req) {
        Employee emp = new Employee(req.getName(), req.getAddress(),
                                    req.getPhone(), req.getUsername(), req.getPincode());
        Employee saved = employeeRepository.save(emp);
        authService.addEmployeeLogin(req.getUsername(), req.getPassword());
        return saved;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /** Returns all couriers, or filters by status when status != null/blank */
    public List<Courier> getAllCouriers(String status) {
        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("all")) {
            return courierRepository.findByStatus(status);
        }
        return courierRepository.findAll();
    }

    /**
     * Generates an Excel workbook summarising couriers created on the given date.
     * If date is null, defaults to today.
     */
    public byte[] generateDailySummaryExcel(LocalDate date) throws IOException {
        if (date == null) date = LocalDate.now();

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end   = date.atTime(23, 59, 59);

        List<Courier> couriers = courierRepository.findByCreatedAtBetween(start, end);

        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = wb.createSheet("Daily Summary");

            // ── Styles ──────────────────────────────────────────────────────
            XSSFCellStyle titleStyle = wb.createCellStyle();
            XSSFFont titleFont = wb.createFont();
            titleFont.setBold(true); titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.WHITE.getIndex());
            titleStyle.setFont(titleFont);
            titleStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)26,(byte)31,(byte)54}, null));
            titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            XSSFCellStyle headerStyle = wb.createCellStyle();
            XSSFFont headerFont = wb.createFont();
            headerFont.setBold(true); headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)26,(byte)115,(byte)232}, null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            XSSFCellStyle altRowStyle = wb.createCellStyle();
            altRowStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)240,(byte)244,(byte)249}, null));
            altRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            altRowStyle.setBorderBottom(BorderStyle.THIN);
            altRowStyle.setBorderTop(BorderStyle.THIN);

            XSSFCellStyle normalRowStyle = wb.createCellStyle();
            normalRowStyle.setBorderBottom(BorderStyle.THIN);

            XSSFCellStyle summaryLabelStyle = wb.createCellStyle();
            XSSFFont boldFont = wb.createFont(); boldFont.setBold(true);
            summaryLabelStyle.setFont(boldFont);
            summaryLabelStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)230,(byte)244,(byte)234}, null));
            summaryLabelStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            XSSFCellStyle currencyStyle = wb.createCellStyle();
            XSSFDataFormat df = wb.createDataFormat();
            currencyStyle.setDataFormat(df.getFormat("\"Rs.\"#,##0.00"));
            currencyStyle.setBorderBottom(BorderStyle.THIN);

            XSSFCellStyle currencyAltStyle = wb.createCellStyle();
            currencyAltStyle.setDataFormat(df.getFormat("\"Rs.\"#,##0.00"));
            currencyAltStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)240,(byte)244,(byte)249}, null));
            currencyAltStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            currencyAltStyle.setBorderBottom(BorderStyle.THIN);

            // ── Title row ────────────────────────────────────────────────────
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(36);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("📦 Daily Courier Summary — " +
                    date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            // ── Sub-header ───────────────────────────────────────────────────
            Row subRow = sheet.createRow(1);
            subRow.setHeightInPoints(20);
            Cell subCell = subRow.createCell(0);
            subCell.setCellValue("Generated: " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            // ── Column headers ───────────────────────────────────────────────
            String[] headers = {
                "Tracking ID","Receiver Name","Destination",
                "Weight (kg)","Cost","Status",
                "Employee Name","Employee Phone","Customer Name","Booked At"
            };
            Row headerRow = sheet.createRow(3);
            headerRow.setHeightInPoints(22);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // ── Data rows ────────────────────────────────────────────────────
            int rowNum = 4;
            double totalRevenue = 0;
            int delivered = 0, inTransit = 0, booked = 0, failed = 0;

            for (Courier c : couriers) {
                Row row = sheet.createRow(rowNum);
                boolean alt = (rowNum % 2 == 0);
                XSSFCellStyle base = alt ? altRowStyle : normalRowStyle;
                XSSFCellStyle curr = alt ? currencyAltStyle : currencyStyle;

                String empName  = c.getAssignedEmployee() != null ? c.getAssignedEmployee().getName()  : "—";
                String empPhone = c.getAssignedEmployee() != null ? String.valueOf(c.getAssignedEmployee().getPhone()) : "—";
                String custName = c.getSender() != null ? c.getSender().getName() : "—";
                String bookedAt = c.getCreatedAt() != null
                        ? c.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm:ss")) : "—";

                String[] vals = {
                    String.valueOf(c.getTrackingID()), c.getReceiverName(),
                    c.getDestination(), String.valueOf(c.getWeight()),
                    "", c.getStatus(), empName, empPhone, custName, bookedAt
                };
                for (int i = 0; i < vals.length; i++) {
                    Cell cell = row.createCell(i);
                    if (i == 4) { // Cost — numeric with currency format
                        cell.setCellValue(c.getCost());
                        cell.setCellStyle(curr);
                    } else {
                        cell.setCellValue(vals[i]);
                        cell.setCellStyle(base);
                    }
                }

                // Tally stats
                totalRevenue += c.getCost();
                switch (c.getStatus()) {
                    case "Delivered"        -> delivered++;
                    case "Booked"           -> booked++;
                    case "Failed Attempt"   -> failed++;
                    default                 -> inTransit++;
                }
                rowNum++;
            }

            // ── Empty state ──────────────────────────────────────────────────
            if (couriers.isEmpty()) {
                Row empty = sheet.createRow(4);
                Cell ec = empty.createCell(0);
                ec.setCellValue("No couriers found for this date.");
                sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 9));
            }

            // ── Summary block ────────────────────────────────────────────────
            int summaryStart = rowNum + 2;
            String[][] summary = {
                {"Total Couriers",    String.valueOf(couriers.size())},
                {"Booked",            String.valueOf(booked)},
                {"In Transit / Out",  String.valueOf(inTransit)},
                {"Delivered",         String.valueOf(delivered)},
                {"Failed Attempts",   String.valueOf(failed)},
                {"Total Revenue",     "Rs." + String.format("%.2f", totalRevenue)}
            };
            for (String[] entry : summary) {
                Row r = sheet.createRow(summaryStart++);
                Cell lbl = r.createCell(0); lbl.setCellValue(entry[0]); lbl.setCellStyle(summaryLabelStyle);
                Cell val = r.createCell(1); val.setCellValue(entry[1]); val.setCellStyle(summaryLabelStyle);
            }

            // ── Column widths ────────────────────────────────────────────────
            int[] widths = {14, 22, 22, 14, 16, 18, 22, 18, 22, 16};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            wb.write(out);
            return out.toByteArray();
        }
    }
}
