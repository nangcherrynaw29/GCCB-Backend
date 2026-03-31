package be.kdg.gc2bbackend.shared.domain;

public interface CurrentUser {
    Integer getId();
    String getEmail();
    String getName();
    Role getRole();
    boolean isAuthenticated();
}