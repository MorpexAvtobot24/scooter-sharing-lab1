package com.course.app.reporting;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FontResourceValidatorTest {

    @Test
    void bundledFontExistsAndIsNotEmpty() {
        FontResourceValidator validator = new FontResourceValidator(
                new DefaultResourceLoader(), "fonts/DejaVuSans.ttf");

        assertDoesNotThrow(validator::validateFontResource);
    }

    @Test
    void missingFontFailsValidation() {
        FontResourceValidator validator = new FontResourceValidator(
                new DefaultResourceLoader(), "fonts/missing-font.ttf");

        assertThrows(IllegalStateException.class, validator::validateFontResource);
    }
}
