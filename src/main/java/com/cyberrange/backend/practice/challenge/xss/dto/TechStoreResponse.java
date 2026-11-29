package com.cyberrange.backend.practice.challenge.xss.dto;

import java.math.BigDecimal;
import java.util.List;

public record TechStoreResponse(

        String challengeName,
        String objective,
        List<Product> products,
        List<HttpRecord> httpRecords,
        List<SourceFile> sourceFiles,
        List<IncidentReport> incidentReports

) {

    public record Product(
            String id,
            String name,
            String category,
            BigDecimal price,
            String description,
            boolean inStock
    ) {
    }

    public record HttpRecord(
            String id,
            String timestamp,
            String method,
            String path,
            int statusCode,
            String request,
            String response
    ) {
    }

    public record SourceFile(
            String id,
            String fileName,
            String language,
            String description,
            String content
    ) {
    }

    public record IncidentReport(
            String id,
            String title,
            String timestamp,
            String severity,
            String description,
            List<String> relatedRecords
    ) {
    }
}