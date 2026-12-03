package com.course.app.reporting;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class GeneratedPdfDocumentRepository {

    private final JdbcTemplate jdbcTemplate;

    public GeneratedPdfDocumentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<GeneratedPdfDocument> findByKey(String documentKey) {
        return jdbcTemplate.query(
                """
                SELECT document_key, file_name, content_type, pdf_content
                FROM generated_pdf_documents WHERE document_key = ?
                """,
                resultSet -> resultSet.next()
                        ? Optional.of(new GeneratedPdfDocument(
                                resultSet.getString("document_key"),
                                resultSet.getString("file_name"),
                                resultSet.getString("content_type"),
                                resultSet.getBytes("pdf_content")))
                        : Optional.empty(),
                documentKey);
    }

    public int insertIfAbsent(GeneratedPdfDocument document) {
        return jdbcTemplate.update(
                """
                INSERT INTO generated_pdf_documents
                    (document_key, file_name, content_type, pdf_content, generated_at)
                VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (document_key) DO NOTHING
                """,
                document.documentKey(),
                document.fileName(),
                document.contentType(),
                document.pdfContent());
    }
}
