package be.kdg.gc2bbackend.usermanagement.api;

import java.util.List;

public record CsvUploadResult(
        int totalRows,
        int created,
        int skipped,
        int invalid,
        List<CsvRowResult> details
) {
    public record CsvRowResult(
            int rowNumber,
            String email,
            String name,
            String status,   // "CREATED", "SKIPPED", "INVALID"
            String reason    // null if created, otherwise explains why
    ) {}
}
