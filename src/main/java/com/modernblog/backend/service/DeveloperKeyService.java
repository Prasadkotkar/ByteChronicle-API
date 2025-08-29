package com.modernblog.backend.service;

import com.modernblog.backend.model.DeveloperKey;
import com.modernblog.backend.repository.DeveloperKeyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeveloperKeyService {

    @Autowired
    private DeveloperKeyRepository developerKeyRepository;

    public String getCurrentKey() {
        return developerKeyRepository.findFirstByOrderByUpdatedAtDesc()
                .map(DeveloperKey::getKeyValue)
                .orElse("SecretKey2025"); // Default key
    }

    public String updateKey(String newKey) {
        // Delete all existing keys and create new one
        developerKeyRepository.deleteAll();
        DeveloperKey developerKey = new DeveloperKey(newKey);
        developerKeyRepository.save(developerKey);
        return newKey;
    }

    public boolean isValidKey(String key) {
        return getCurrentKey().equals(key);
    }
}
