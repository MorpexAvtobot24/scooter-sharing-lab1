package com.course.app.reporting;

public class ReportLimitExceededException extends RuntimeException {

    public ReportLimitExceededException(int maxRecords) {
        super("PDF-звіт обмежено " + maxRecords
                + " самокатами. Скористайтеся потоковим CSV-експортом.");
    }
}
