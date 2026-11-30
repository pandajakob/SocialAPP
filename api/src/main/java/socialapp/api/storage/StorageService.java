package socialapp.api.storage;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import socialapp.api.authentication.AuthService;
import socialapp.api.users.User;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class StorageService {

    private final S3Presigner s3Presigner;
    private final AuthService authService;
    private final StorageProperties storageProperties;

    private static final Map<String, String> ALLOWED_FILE_EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png",  "png",
            "image/webp", "webp",
            "image/gif",  "gif"
    );
    public StorageService(S3Presigner s3Presigner, AuthService authService, StorageProperties storageProperties) {
        this.s3Presigner = s3Presigner;
        this.authService = authService;
        this.storageProperties = storageProperties;
    }

    public String getPresignedPutUrl(Authentication authentication, PresignRequest presignRequest) {

        User user = authService.getUserFromAuth(authentication);
        String picture_key = pictureKeyGenerator(user.getId(), presignRequest);
        return createPresignedPutUrl(picture_key, presignRequest);
    }

    private String pictureKeyGenerator(UUID userId, PresignRequest presignRequest) {
        String file_extension = ALLOWED_FILE_EXTENSIONS.get(presignRequest.contentType());
        if (file_extension == null) {
            throw new ContentTypeNotAllowedException(
                            "Content type not allowed for file upload: " + presignRequest.contentType()
            );
        }
        return "users/"+userId.toString()+"/pictures/"+ UUID.randomUUID().toString()+ "." + file_extension;
    }

    private String createPresignedPutUrl(String keyName, PresignRequest presignRequest) {
        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(storageProperties.getBucketName())
                .key(keyName)
                .contentType(presignRequest.contentType())
                .build();

        PutObjectPresignRequest putObjectpresignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))  // The URL will expire in 10 minutes.
                .putObjectRequest(objectRequest)
                .build();

        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(putObjectpresignRequest);
        return presignedRequest.url().toExternalForm();
    }


}
