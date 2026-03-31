package be.kdg.gc2bbackend.usermanagement.application;


import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import be.kdg.gc2bbackend.usermanagement.api.CsvUploadResult;
import be.kdg.gc2bbackend.usermanagement.api.CsvUploadResult.CsvRowResult;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CsvUserImportService {

    private final UserJpaRepository userJpaRepository;

    public CsvUserImportService(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    public CsvUploadResult importUsers(MultipartFile file) throws IOException, CsvException {
        List<CsvRowResult> details = new ArrayList<>();
        int created = 0, skipped = 0, invalid = 0;

        try (CSVReader reader = new CSVReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            List<String[]> rows = reader.readAll();

            // Skip header row
            if (rows.isEmpty()) {
                return new CsvUploadResult(0, 0, 0, 0, details);
            }

            List<String[]> dataRows = rows.subList(1, rows.size());

            for (int i = 0; i < dataRows.size(); i++) {
                int rowNumber = i + 2; // +2 because row 1 is header, and we're 1-indexed
                String[] cols = dataRows.get(i);

                // Validate minimum columns
                if (cols.length < 7) {
                    details.add(new CsvRowResult(rowNumber, getSafe(cols, 0), getSafe(cols, 1),
                            "INVALID", "Row has fewer than 7 columns"));
                    invalid++;
                    continue;
                }

                String email        = cols[0].trim();
                String firstName    = cols[1].trim();
                String lastName     = cols[2].trim();
                String phoneNumber  = cols[3].trim();
                String institutionStr = cols[4].trim();
                String major        = cols[5].trim();
                String yearStr      = cols[6].trim();

                String fullName = firstName + " " + lastName;

                // Validate required fields
                String validationError = validate(email, firstName, lastName, phoneNumber, institutionStr, major, yearStr);
                if (validationError != null) {
                    details.add(new CsvRowResult(rowNumber, email, fullName, "INVALID", validationError));
                    invalid++;
                    continue;
                }

                // Check if already exists
                if (userJpaRepository.findByEmail(email).isPresent()) {
                    details.add(new CsvRowResult(rowNumber, email, fullName, "SKIPPED", "Email already exists"));
                    skipped++;
                    continue;
                }

                // Parse fields
                Integer institutionId = parseInstitution(institutionStr);
                Integer year = Integer.parseInt(yearStr);

                // Create user
                UserJpaEntity user = new UserJpaEntity(
                        email, firstName, lastName, Role.STUDENT,
                        null, null, null,
                        LocalDateTime.now(), true
                );
                user.setPhoneNumber(phoneNumber);
                user.setInstitutionId(institutionId);
                user.setMajor(major);
                user.setYear(year);
                user.setStatus(UserStatus.APPROVED);
                user.setActive(true);

                userJpaRepository.save(user);
                details.add(new CsvRowResult(rowNumber, email, fullName, "CREATED", null));
                created++;
            }
        }

        return new CsvUploadResult(created + skipped + invalid, created, skipped, invalid, details);
    }

    private String validate(String email, String firstName, String lastName,
                            String phone, String institution, String major, String year) {
        if (email.isEmpty()) return "Missing email";
        if (!email.contains("@")) return "Invalid email format";
        if (firstName.isEmpty()) return "Missing first name";
        if (lastName.isEmpty()) return "Missing last name";
        if (phone.isEmpty()) return "Missing phone number";
        if (institution.isEmpty()) return "Missing institution";
        if (major.isEmpty()) return "Missing major";
        if (year.isEmpty()) return "Missing year";
        try {
            int y = Integer.parseInt(year);
            if (y < 1 || y > 4) return "Year must be between 1 and 4";
        } catch (NumberFormatException e) {
            return "Year must be a number";
        }
        return null; // valid
    }

    //This is now hardcoded for now
    private Integer parseInstitution(String value) {
        // Accept either "BCIT" or "1"
        if (value.equalsIgnoreCase("BCIT")) return 1;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 1; // default to BCIT
        }
    }

    private String getSafe(String[] cols, int index) {
        return index < cols.length ? cols[index].trim() : "";
    }
}
