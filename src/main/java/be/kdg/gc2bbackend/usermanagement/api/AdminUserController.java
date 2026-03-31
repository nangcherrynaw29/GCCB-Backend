package be.kdg.gc2bbackend.usermanagement.api;


import be.kdg.gc2bbackend.usermanagement.application.AdminUserService;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import be.kdg.gc2bbackend.usermanagement.application.CsvUserImportService;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final CsvUserImportService csvUserImportService;

    public AdminUserController(AdminUserService adminUserService, CsvUserImportService csvUserImportService) {
        this.adminUserService = adminUserService;
        this.csvUserImportService = csvUserImportService;
    }

    @GetMapping
    public List<AdminUserResponse> getAllUsers() {
        return adminUserService.getAllUsers().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public AdminUserResponse getUserById(@PathVariable Integer id) {
        UserJpaEntity user = adminUserService.getUserById(id);
        return toResponse(user);
    }



    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Integer id) {
        adminUserService.deleteUser(id);
    }
    private AdminUserResponse toResponse(UserJpaEntity user) {
        return AdminUserResponse.from(user, resolveInstitutionName(user));
    }


    private String resolveInstitutionName(UserJpaEntity user) {
        return user.getInstitutionId() != null ? "Institution " + user.getInstitutionId() : "Not assigned";
    }


    @PostMapping("/{id}/approve")
    public AdminUserResponse approveUser(@PathVariable Integer id) {
        UserJpaEntity user = adminUserService.approveUser(id);
        return toResponse(user);
    }

    @PostMapping("/{id}/reject")
    public AdminUserResponse rejectUser(@PathVariable Integer id,
                                        @Valid @RequestBody RejectUserRequest request) {
        UserJpaEntity user = adminUserService.rejectUser(id, request.reason());
        return toResponse(user);
    }

    @PostMapping("/{id}/ban")
    public AdminUserResponse banUser(@PathVariable Integer id) {
        UserJpaEntity user = adminUserService.banUser(id);
        return toResponse(user);
    }

    @PostMapping("/{id}/unban")
    public AdminUserResponse unbanUser(@PathVariable Integer id) {
        UserJpaEntity user = adminUserService.unbanUser(id);
        return toResponse(user);
    }



    //csv file upload
    @PostMapping("/import")
    public CsvUploadResult importUsers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.endsWith(".csv")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only CSV files are accepted");
        }

        try {
            return csvUserImportService.importUsers(file);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to process file: " + e.getMessage());
        }
    }

    @GetMapping("/import/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException, IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=students-template.csv");
        response.getWriter().write("email,firstName,lastName,phoneNumber,institutionId,major,year");
        response.getWriter().flush();
    }

}
