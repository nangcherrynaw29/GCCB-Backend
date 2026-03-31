package be.kdg.gc2bbackend.usermanagement.domain;

import be.kdg.gc2bbackend.shared.domain.Role;

import java.time.LocalDateTime;

public class User {

    private final Integer id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private Integer institutionId;
    private String address;
    private String phoneNumber;
    private final LocalDateTime createdAt;
    private boolean active;

    public User(Integer id,
                String email,
                String firstName,
                String lastName,
                Role role,
                Integer institutionId,
                String address,
                String phoneNumber,
                LocalDateTime createdAt,
                boolean active) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.institutionId = institutionId;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.createdAt = createdAt;
        this.active = active;
    }

    public static User newStudent(String email, String firstName, String lastName, Integer institutionId) {
        return new User(null, email, firstName, lastName, Role.STUDENT, institutionId,
                null, null, LocalDateTime.now(), true);
    }

    public void promote(Role newRole) {
        if (newRole == null) throw new IllegalArgumentException("Role cannot be null");
        this.role = newRole;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN || role == Role.SUPERADMIN;
    }

    public boolean isSuperAdmin() {
        return role == Role.SUPERADMIN;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Integer getId() { return id; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Role getRole() { return role; }
    public Integer getInstitutionId() { return institutionId; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isActive() { return active; }

}