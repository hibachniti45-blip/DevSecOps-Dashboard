package com.example.devsecops;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "http://localhost:4200")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    // ================= PDF EXPORT =================
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {

        Project project = exportService.getProject(id);
        byte[] pdf = exportService.generatePdf(id);

        String fileName = safeFileName(project.getName()) + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // ================= EXCEL EXPORT =================
    @GetMapping("/excel/{id}")
    public ResponseEntity<byte[]> exportExcel(@PathVariable Long id) {

        Project project = exportService.getProject(id);
        byte[] excel = exportService.generateExcel(id);

        String fileName = safeFileName(project.getName()) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }

    // ================= SAFE FILE NAME =================
    private String safeFileName(String name) {

        if (name == null || name.isBlank()) {
            return "project_" + System.currentTimeMillis();
        }

        return name.trim()
                .toLowerCase()
                .replace(" ", "_")
                .replace("-", "_")
                .replaceAll("[^a-z0-9_]", "");
    }
}