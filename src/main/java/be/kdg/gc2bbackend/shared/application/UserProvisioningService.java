package be.kdg.gc2bbackend.shared.application;

import java.util.List;

public interface UserProvisioningService {
    void provisionUser(String email, String firstName, String lastName, List<String> roles);
}
