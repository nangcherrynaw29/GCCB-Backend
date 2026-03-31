package be.kdg.gc2bbackend.shared.application;

import be.kdg.gc2bbackend.shared.domain.UserInfo;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface UserQueryService {
    Optional<UserInfo> findByEmail(String email);
    Optional<UserInfo> findById(Integer id);
    Map<Integer, UserInfo> findAllByIds(Set<Integer> ids);
    List<UserInfo> findAdminsByInstitutionId(Integer institutionId);
}