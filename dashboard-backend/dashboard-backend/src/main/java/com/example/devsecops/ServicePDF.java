package com.example.devsecops;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class ServicePDF {

    public byte[] generate(ProjectReportDTO data) {

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);

            PdfWriter.getInstance(doc, out);
            doc.open();

            try {
                Image logo = Image.getInstance("src/main/resources/static/logo.png");
                logo.scaleToFit(80, 80);
                logo.setAlignment(Image.ALIGN_LEFT);
                doc.add(logo);
            } catch (Exception e) {
            }

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("DEVSECOPS REPORT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            Font normal = new Font(Font.FontFamily.HELVETICA, 11);
            Paragraph date = new Paragraph(
                    "Generated on: " + java.time.LocalDate.now(),
                    normal
            );
            date.setAlignment(Element.ALIGN_RIGHT);
            doc.add(date);

            doc.add(new Paragraph("--------------------------------------------------"));
            doc.add(new Paragraph(" "));

            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);

            doc.add(new Paragraph("1. PROJECT INFORMATION", sectionFont));
            doc.add(new Paragraph(" "));

            doc.add(createTable(new String[][]{
                    {"ID", String.valueOf(data.getProject().getId())},
                    {"Name", data.getProject().getName()}
            }));

            doc.add(new Paragraph("2. SONARCLOUD ANALYSIS", sectionFont));
            doc.add(new Paragraph(" "));

            // ✅ FRONTEND
            if (data.getSonarFrontend() != null) {

                doc.add(new Paragraph("Frontend"));

                String qg = data.getSonarFrontend().getQualityGate();

                PdfPTable table = createTable(new String[][]{
                        {"Bugs", String.valueOf(data.getSonarFrontend().getBugs())},
                        {"Vulnerabilities", String.valueOf(data.getSonarFrontend().getVulnerabilities())},
                        {"Code Smells", String.valueOf(data.getSonarFrontend().getCodeSmells())},
                        {"Last Analysis", formatDate(data.getSonarFrontend().getAnalysisDate())},
                        {"Quality Gate", qg}
                });

                if ("OK".equalsIgnoreCase(qg)) {
                    table.getRow(4).getCells()[1]
                            .setBackgroundColor(new BaseColor(34, 197, 94, 38));
                } else {
                    table.getRow(4).getCells()[1]
                            .setBackgroundColor(new BaseColor(239, 68, 68, 38));
                }

                doc.add(table);
            }

            // ✅ BACKEND
            if (data.getSonarBackend() != null) {

                doc.add(new Paragraph("Backend"));

                String qg = data.getSonarBackend().getQualityGate();

                PdfPTable table = createTable(new String[][]{
                        {"Bugs", String.valueOf(data.getSonarBackend().getBugs())},
                        {"Vulnerabilities", String.valueOf(data.getSonarBackend().getVulnerabilities())},
                        {"Code Smells", String.valueOf(data.getSonarBackend().getCodeSmells())},
                        {"Last Analysis", formatDate(data.getSonarBackend().getAnalysisDate())},
                        {"Quality Gate", qg}
                });

                if ("OK".equalsIgnoreCase(qg)) {
                    table.getRow(4).getCells()[1]
                            .setBackgroundColor(new BaseColor(34, 197, 94, 38));
                } else {
                    table.getRow(4).getCells()[1]
                            .setBackgroundColor(new BaseColor(239, 68, 68, 38));
                }

                doc.add(table);
            }

            // ❌ aucun sonar
            if (data.getSonarFrontend() == null && data.getSonarBackend() == null) {
                doc.add(new Paragraph("No SonarCloud data available.", normal));
            }


            doc.add(new Paragraph("3. DEPLOYMENT STATUS (ARGOCD)", sectionFont));
            doc.add(new Paragraph(" "));

            if (data.getArgocd() != null) {

            	PdfPTable argoTable = createTable(new String[][]{
                    {"Sync Status", data.getArgocd().getSyncStatus()},
                    {"Health Status", data.getArgocd().getHealthStatus()},
                    {"Last Deployment", formatStringDate(data.getArgocd().getLastSyncDate())}
            });


                doc.add(argoTable);

            } else {
                doc.add(new Paragraph("Application not deployed.", normal));
            }

            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("--------------------------------------------------"));

            Font footerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC);
            Paragraph footer = new Paragraph(
                    "Generated by DevSecOps Platform",
                    footerFont
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private PdfPTable createTable(String[][] data) {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(5);
        table.setSpacingAfter(10);

        for (String[] row : data) {

            PdfPCell key = new PdfPCell(new Phrase(row[0]));
            key.setBackgroundColor(new BaseColor(240, 240, 240));
            key.setPadding(8);

            PdfPCell value = new PdfPCell(new Phrase(row[1]));
            value.setPadding(8);

            table.addCell(key);
            table.addCell(value);
        }

        return table;
    }
    
    
    
    private String formatDate(java.time.OffsetDateTime date) {
        if (date == null) return "N/A";

        return date.toLocalDateTime()
                .toString()
                .replace("T", " ");
    }
    
    
    private String formatStringDate(String date) {
        if (date == null || date.isEmpty()) return "N/A";

        return date.replace("T", " ").replace("Z", "");
    }


    
    
}
