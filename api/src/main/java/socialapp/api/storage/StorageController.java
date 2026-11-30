package socialapp.api.storage;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/storage")
public class StorageController {

    private final StorageService storageService;

    public StorageController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/presigned-put-url")
    public ResponseEntity<?> getPresignedUploadURL(
            Authentication authentication,
            @RequestBody PresignRequest request) {
        String resp = storageService.getPresignedPutUrl(authentication, request);
        return ResponseEntity.ok(resp);
    }

}
