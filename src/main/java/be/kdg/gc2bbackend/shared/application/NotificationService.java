package be.kdg.gc2bbackend.shared.application;

public interface NotificationService {
    void save(Integer userId, String type, String message);
}
