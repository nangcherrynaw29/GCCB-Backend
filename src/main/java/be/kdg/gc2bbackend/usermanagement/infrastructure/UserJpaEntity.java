package be.kdg.gc2bbackend.usermanagement.infrastructure;

import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "institution_id")
    private Integer institutionId;

    private String address;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean active;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false)
    private UserStatus status=UserStatus.PENDING ;

    @Column
    private String major;

    @Column
    private Integer year;

    @Column
    private LocalDate birthdate;

    @Column(name = "profile_picture_url", length = 500)
    private String profilePictureUrl;

    protected UserJpaEntity() {}

    public UserJpaEntity(String email, String firstName, String lastName, Role role,
                         Integer institutionId, String address, String phoneNumber,
                         LocalDateTime createdAt, boolean active) {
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

    public Integer getId() {return id;}
    public String getEmail() {return email;}
    public String getFirstName() {return firstName;}
    public String getLastName() {return lastName;}
    public Role getRole() {return role;}
    public Integer getInstitutionId() {return institutionId;}
    public String getAddress() {return address;}
    public String getPhoneNumber() {return phoneNumber;}
    public LocalDateTime getCreatedAt() {return createdAt;}
    public boolean isActive() {return active;}

    public void setRole(Role role) {this.role = role;}
    public void setActive(boolean active) {this.active = active;}
    public void setFirstName(String firstName) {this.firstName = firstName;}
    public void setLastName(String lastName) {this.lastName = lastName;}

    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setInstitutionId(Integer institutionId) {
        this.institutionId = institutionId;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public String getMajor() {
        return major;
    }

    public Integer getYear() {
        return year;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }
}
