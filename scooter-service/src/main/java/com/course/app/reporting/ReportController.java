package com.course.app.reporting;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private static final MediaType PDF_MEDIA_TYPE = MediaType.APPLICATION_PDF;
    private static final MediaType CSV_MEDIA_TYPE = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final ReportingService reportingService;

    public ReportController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping(value = "/receipts/{scooterId}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getRentalReceipt(@PathVariable long scooterId) {
        byte[] pdf = reportingService.createRentalReceipt(scooterId);
        return pdfResponse(pdf, "scooter-" + scooterId + "-rental-receipt.pdf");
    }

    @GetMapping(value = "/admin/scooters.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> getAdminFleetPdf() {
        byte[] pdf = reportingService.createAdminFleetReport();
        return pdfResponse(pdf, "scooter-fleet-report.pdf");
    }

    @GetMapping(value = "/admin/scooters.csv", produces = "text/csv")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StreamingResponseBody> getAdminFleetCsv() {
        StreamingResponseBody body = reportingService::writeAdminFleetCsv;
        return ResponseEntity.ok()
                .contentType(CSV_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("scooter-fleet-report.csv", StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(body);
    }

    @GetMapping(value = "/passports/{scooterId}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getScooterPassport(@PathVariable long scooterId) {
        PdfDelivery delivery = reportingService.getScooterPassport(scooterId);
        GeneratedPdfDocument document = delivery.document();
        return ResponseEntity.ok()
                .contentType(PDF_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(document.fileName()).build().toString())
                .header("X-Document-Cache", delivery.cacheStatus())
                .body(document.pdfContent());
    }

    private static ResponseEntity<byte[]> pdfResponse(byte[] pdf, String fileName) {
        return ResponseEntity.ok()
                .contentType(PDF_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .body(pdf);
    }
}
