package com.example.devsecops;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.OffsetDateTime;

@Service
public class ServiceExcel {

    public byte[] generate(ProjectReportDTO data) {

        try (Workbook wb = new XSSFWorkbook()) {

            Sheet sheet = wb.createSheet("DevSecOps Report");

            int row = 0;

            CellStyle titleStyle = wb.createCellStyle();
            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);

            Row title = sheet.createRow(row++);
            Cell titleCell = title.createCell(0);
            titleCell.setCellValue("DEVSECOPS REPORT");
            titleCell.setCellStyle(titleStyle);

            row += 2;

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            setThickBorder(headerStyle);

            CellStyle tableStyle = wb.createCellStyle();
            setThickBorder(tableStyle);

            CellStyle qgOkStyle = wb.createCellStyle();
            qgOkStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            qgOkStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setThickBorder(qgOkStyle);

            CellStyle qgBadStyle = wb.createCellStyle();
            qgBadStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            qgBadStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setThickBorder(qgBadStyle);

            row = createTable(sheet, row, "PROJECT INFORMATION", headerStyle, tableStyle, new String[][]{
                    {"ID", String.valueOf(data.getProject().getId())},
                    {"Name", data.getProject().getName()}
            });


         // FRONTEND
            if (data.getSonarFrontend() != null) {

                row = createTable(sheet, row,
                        "SONARCLOUD - FRONTEND",
                        headerStyle, tableStyle,
                        new String[][]{
                                {"Bugs", String.valueOf(data.getSonarFrontend().getBugs())},
                                {"Vulnerabilities", String.valueOf(data.getSonarFrontend().getVulnerabilities())},
                                {"Code Smells", String.valueOf(data.getSonarFrontend().getCodeSmells())},
                                {"Last Analysis", formatDate(data.getSonarFrontend().getAnalysisDate())}
                        });

                Row qgRow = sheet.createRow(row++);

                Cell qgLabel = qgRow.createCell(0);
                qgLabel.setCellValue("Quality Gate");
                qgLabel.setCellStyle(tableStyle);

                Cell qgValue = qgRow.createCell(1);
                qgValue.setCellValue(data.getSonarFrontend().getQualityGate());

                if ("OK".equalsIgnoreCase(data.getSonarFrontend().getQualityGate())) {
                    qgValue.setCellStyle(qgOkStyle);
                } else {
                    qgValue.setCellStyle(qgBadStyle);
                }

                row++;
            }

            // BACKEND
            if (data.getSonarBackend() != null) {

                row = createTable(sheet, row,
                        "SONARCLOUD - BACKEND",
                        headerStyle, tableStyle,
                        new String[][]{
                                {"Bugs", String.valueOf(data.getSonarBackend().getBugs())},
                                {"Vulnerabilities", String.valueOf(data.getSonarBackend().getVulnerabilities())},
                                {"Code Smells", String.valueOf(data.getSonarBackend().getCodeSmells())},
                                {"Last Analysis", formatDate(data.getSonarBackend().getAnalysisDate())}
                        });

                Row qgRow = sheet.createRow(row++);

                Cell qgLabel = qgRow.createCell(0);
                qgLabel.setCellValue("Quality Gate");
                qgLabel.setCellStyle(tableStyle);

                Cell qgValue = qgRow.createCell(1);
                qgValue.setCellValue(data.getSonarBackend().getQualityGate());

                if ("OK".equalsIgnoreCase(data.getSonarBackend().getQualityGate())) {
                    qgValue.setCellStyle(qgOkStyle);
                } else {
                    qgValue.setCellStyle(qgBadStyle);
                }

                row++;
            }


            ArgoCDStatsDTO argocd = data.getArgocd();

            if (argocd != null) {

                row = createTable(sheet, row, "DEPLOYMENT STATUS (ARGOCD)", headerStyle, tableStyle, new String[][]{
                        {"Sync Status", argocd.getSyncStatus()},
                        {"Health Status", argocd.getHealthStatus()},
                        {"Last Deployment", formatStringDate(argocd.getLastSyncDate())}
                });
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Excel error", e);
        }
    }


    private int createTable(Sheet sheet, int rowStart, String title,
                            CellStyle headerStyle,
                            CellStyle tableStyle,
                            String[][] data) {

        Row section = sheet.createRow(rowStart++);
        Cell cell = section.createCell(0);

        CellStyle sectionStyle = sheet.getWorkbook().createCellStyle();
        Font sectionFont = sheet.getWorkbook().createFont();
        sectionFont.setBold(true);
        sectionFont.setFontHeightInPoints((short) 12);
        sectionStyle.setFont(sectionFont);

        cell.setCellValue(title);
        cell.setCellStyle(sectionStyle);

        rowStart++;

        Row header = sheet.createRow(rowStart++);

        Cell h1 = header.createCell(0);
        h1.setCellValue("FIELD");
        h1.setCellStyle(headerStyle);

        Cell h2 = header.createCell(1);
        h2.setCellValue("VALUE");
        h2.setCellStyle(headerStyle);

        for (String[] rData : data) {

            Row r = sheet.createRow(rowStart++);

            Cell c1 = r.createCell(0);
            c1.setCellValue(rData[0]);
            c1.setCellStyle(tableStyle);

            Cell c2 = r.createCell(1);
            c2.setCellValue(rData[1]);
            c2.setCellStyle(tableStyle);
        }

        rowStart++;
        return rowStart;
    }


    private void setThickBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.MEDIUM);
        style.setBorderBottom(BorderStyle.MEDIUM);
        style.setBorderLeft(BorderStyle.MEDIUM);
        style.setBorderRight(BorderStyle.MEDIUM);
    }

    private String formatDate(OffsetDateTime date) {
        if (date == null) return "N/A";
        return date.toLocalDateTime().toString().replace("T", " ");
    }

    private String formatStringDate(String date) {
        if (date == null || date.isEmpty()) return "N/A";
        return date.replace("T", " ").replace("Z", "");
    }
}
