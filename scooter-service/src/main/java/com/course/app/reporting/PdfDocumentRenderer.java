package com.course.app.reporting;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

@Component
public class PdfDocumentRenderer {

    private final Configuration freemarker;
    private final ResourceLoader resourceLoader;
    private final String fontPath;

    public PdfDocumentRenderer(
            Configuration freemarker,
            ResourceLoader resourceLoader,
            @Value("${app.reporting.font-path:fonts/DejaVuSans.ttf}") String fontPath) {
        this.freemarker = freemarker;
        this.resourceLoader = resourceLoader;
        this.fontPath = fontPath;
    }

    public byte[] render(String templateName, Map<String, Object> model) {
        try {
            Template template = freemarker.getTemplate(templateName);
            StringWriter html = new StringWriter();
            template.process(model, html);

            Resource font = resourceLoader.getResource("classpath:" + fontPath);
            String fontUrl = font.getURL().toExternalForm();
            String baseUri = fontUrl.substring(0, fontUrl.length() - fontPath.length());
            try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                PdfRendererBuilder builder = new PdfRendererBuilder();
                builder.withHtmlContent(html.toString(), baseUri);
                builder.toStream(output);
                builder.run();
                return output.toByteArray();
            }
        } catch (IOException | TemplateException | RuntimeException exception) {
            if (exception instanceof PdfGenerationException pdfException) {
                throw pdfException;
            }
            throw new PdfGenerationException("Не вдалося створити PDF-документ", exception);
        }
    }
}
