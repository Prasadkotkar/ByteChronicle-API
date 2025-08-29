package com.modernblog.backend.controller;

import com.modernblog.backend.service.DeveloperKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/developer")
@CrossOrigin(origins = "http://localhost:3000")
public class DeveloperKeyController {

    @Autowired
    private DeveloperKeyService developerKeyService;

    @GetMapping("/key")
    public ResponseEntity<Map<String, String>> getCurrentKey() {
        String currentKey = developerKeyService.getCurrentKey();
        return ResponseEntity.ok(Map.of("key", currentKey));
    }

    @PutMapping("/key")
    public ResponseEntity<Map<String, String>> updateKey(@RequestBody Map<String, String> request) {
        String newKey = request.get("key");
        if (newKey == null || newKey.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Key cannot be empty"));
        }
        
        String updatedKey = developerKeyService.updateKey(newKey.trim());
        return ResponseEntity.ok(Map.of("key", updatedKey, "message", "Key updated successfully"));
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Boolean>> validateKey(@RequestBody Map<String, String> request) {
        String key = request.get("key");
        boolean isValid = developerKeyService.isValidKey(key);
        return ResponseEntity.ok(Map.of("valid", isValid));
    }
}
