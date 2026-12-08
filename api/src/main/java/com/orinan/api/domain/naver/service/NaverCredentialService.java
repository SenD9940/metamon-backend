package com.orinan.api.domain.naver.service;

import com.orinan.db.platform.NaverCredentialEntity;
import com.orinan.db.platform.NaverCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NaverCredentialService {

    private final NaverCredentialRepository repository;

    public Optional<NaverCredentialEntity> find(Long workspaceId) {
        return repository.findByWorkspaceId(workspaceId);
    }

    public void save(NaverCredentialEntity credential) {
        repository.save(credential);
    }

    public void delete(NaverCredentialEntity credential) {
        repository.delete(credential);
    }
}
