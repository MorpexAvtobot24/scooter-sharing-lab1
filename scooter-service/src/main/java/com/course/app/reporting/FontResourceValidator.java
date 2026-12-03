package com.course.app.reporting;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class FontResourceValidator {

    private final ResourceLoader resourceLoader;
    private final String fontPath;

    public FontResourceValidator(
            ResourceLoader resourceLoader,
            @Value("${app.reporting.font-path:fonts/DejaVuSans.ttf}") String fontPath) {
        this.resourceLoader = resourceLoader;
        this.fontPath = fontPath;
    }

    @PostConstruct
    public void validateFontResource() {
        Resource font = resourceLoader.getResource("classpath:" + fontPath);
        try {
            if (!font.exists() || !font.isReadable() || font.contentLength() <= 0) {
                throw new IllegalStateException("Reporting font is missing or empty: " + fontPath);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read reporting font: " + fontPath, exception);
        }
    }
}
