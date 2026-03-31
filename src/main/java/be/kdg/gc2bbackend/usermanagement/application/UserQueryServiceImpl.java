package be.kdg.gc2bbackend.usermanagement.application;

import be.kdg.gc2bbackend.shared.application.UserQueryService;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserQueryServiceImpl implements UserQueryService {

    private final UserJpaRepository userJpaRepository;
    private final UserMapper userMapper;

    public UserQueryServiceImpl(UserJpaRepository userJpaRepository, UserMapper userMapper) {
        this.userJpaRepository = userJpaRepository;
        this.userMapper = userMapper;
    }

    @Override
    public Optional<UserInfo> findByEmail(String email) {
        return userJpaRepository.findByEmail(email)
                .map(userMapper::toInfo);
    }

    @Override
    public Optional<UserInfo> findById(Integer id) {
        return userJpaRepository.findById(id)
                .map(userMapper::toInfo);
    }

    @Override
    public Map<Integer, UserInfo> findAllByIds(Set<Integer> ids) {
        return userJpaRepository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(
                        UserJpaEntity::getId,
                        userMapper::toInfo
                ));
    }

    @Override
    public List<UserInfo> findAdminsByInstitutionId(Integer institutionId) {
        return userJpaRepository.findAdminsByInstitutionId(institutionId)
                .stream()
                .map(userMapper::toInfo)
                .toList();
    }
}