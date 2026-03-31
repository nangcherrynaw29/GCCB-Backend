
import be.kdg.gc2bbackend.usermanagement.api.CsvUploadResult;
import be.kdg.gc2bbackend.usermanagement.application.CsvUserImportService;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CsvUserImportServiceTest {

    @Mock private UserJpaRepository userJpaRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CsvUserImportService csvUserImportService;

    @Test
    void importUsers_validRow_shouldCreateUser() throws Exception {
        String csv = "email,firstName,lastName,phoneNumber,institutionId,major,year\n" +
                "new@test.com,John,Doe,0123456789,1,Computer Science,2\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.csv", "text/csv", csv.getBytes());

        when(userJpaRepository.findByEmail("new@test.com")).thenReturn(Optional.empty());
        when(userJpaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CsvUploadResult result = csvUserImportService.importUsers(file);

        assertThat(result.created()).isEqualTo(1);
        assertThat(result.skipped()).isEqualTo(0);
        assertThat(result.invalid()).isEqualTo(0);
    }

    @Test
    void importUsers_existingEmail_shouldSkip() throws Exception {
        String csv = "email,firstName,lastName,phoneNumber,institutionId,major,year\n" +
                "existing@test.com,Jane,Doe,0123456789,1,Business,1\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.csv", "text/csv", csv.getBytes());

        when(userJpaRepository.findByEmail("existing@test.com"))
                .thenReturn(Optional.of(mock(be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity.class)));

        CsvUploadResult result = csvUserImportService.importUsers(file);

        assertThat(result.skipped()).isEqualTo(1);
        assertThat(result.created()).isEqualTo(0);
    }

    @Test
    void importUsers_invalidEmail_shouldMarkInvalid() throws Exception {
        String csv = "email,firstName,lastName,phoneNumber,institutionId,major,year\n" +
                "not-an-email,John,Doe,0123456789,1,Computer Science,2\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.csv", "text/csv", csv.getBytes());

        CsvUploadResult result = csvUserImportService.importUsers(file);

        assertThat(result.invalid()).isEqualTo(1);
        assertThat(result.created()).isEqualTo(0);
    }

    @Test
    void importUsers_missingRequiredField_shouldMarkInvalid() throws Exception {
        String csv = "email,firstName,lastName,phoneNumber,institutionId,major,year\n" +
                ",John,Doe,0123456789,1,Computer Science,2\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.csv", "text/csv", csv.getBytes());

        CsvUploadResult result = csvUserImportService.importUsers(file);

        assertThat(result.invalid()).isEqualTo(1);
    }
}
