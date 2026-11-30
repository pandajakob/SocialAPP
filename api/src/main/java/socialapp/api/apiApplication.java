package socialapp.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import socialapp.api.storage.StorageService;
import software.amazon.awssdk.services.s3.S3Client;

@SpringBootApplication
public class apiApplication {

    public static void main(String[] args) {
        SpringApplication.run(apiApplication.class, args);
        System.out.println("Swagger UI: "+"http://localhost:8080/api/swagger-ui/index.html");
    }


}
