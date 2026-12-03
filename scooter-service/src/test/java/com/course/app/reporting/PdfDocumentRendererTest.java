package com.course.app.reporting;

import freemarker.template.Configuration;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfDocumentRendererTest {

    @Test
    void rendersValidPdfWithUkrainianText() throws Exception {
        Configuration configuration = new Configuration(Configuration.VERSION_2_3_34);
        configuration.setClassForTemplateLoading(PdfDocumentRenderer.class, "/templates");
        configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
        PdfDocumentRenderer renderer = new PdfDocumentRenderer(
                configuration, new DefaultResourceLoader(), "fonts/DejaVuSans.ttf");
        ScooterRentalReceiptDto receipt = new ScooterRentalReceiptDto(
                "RENTAL-1",
                "03.12.2026 23:00:00 EET",
                "SC-1",
                "Модель Україна",
                60,
                "Демонстраційний розрахунок оренди",
                new BigDecimal("0.25"),
                new BigDecimal("15.00"),
                new BigDecimal("10.00"),
                new BigDecimal("1.50"),
                new BigDecimal("13.50"));
        byte[] pdf = renderer.render("receipt.ftlh", Map.of("receipt", receipt));

        assertTrue(new String(pdf, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-"));
        try (var document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Квитанція"), text);
            assertTrue(text.contains("Модель") && text.contains("Україна"), text);
            assertTrue(text.contains("До сплати"), text);
        }
    }

    @Test
    void templateFailureIsWrappedAsPdfGenerationException() {
        Configuration configuration = new Configuration(Configuration.VERSION_2_3_34);
        configuration.setClassForTemplateLoading(PdfDocumentRenderer.class, "/templates");
        PdfDocumentRenderer renderer = new PdfDocumentRenderer(
                configuration, new DefaultResourceLoader(), "fonts/DejaVuSans.ttf");

        org.junit.jupiter.api.Assertions.assertThrows(
                PdfGenerationException.class, () -> renderer.render("missing.ftlh", Map.of()));
    }
}
