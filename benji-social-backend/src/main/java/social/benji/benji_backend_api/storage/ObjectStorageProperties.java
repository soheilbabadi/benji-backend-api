package social.benji.benji_backend_api.storage;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.object-storage")
public record ObjectStorageProperties(
        String endpoint,
        String accessKey,
        String secretKey,
        String region,
        String bucketName,
        boolean pathStyleAccessEnabled,
        Duration connectionTimeout,
        Duration requestTimeout,
        int presignExpiryMinutes) {

    public ObjectStorageProperties {
        if (region == null || region.isBlank()) {
            region = "us-east-1";
        }
        if (bucketName == null || bucketName.isBlank()) {
            bucketName = "benji-bucket";
        }
        if (connectionTimeout == null) {
            connectionTimeout = Duration.ofSeconds(10);
        }
        if (requestTimeout == null) {
            requestTimeout = Duration.ofSeconds(60);
        }
        if (presignExpiryMinutes <= 0) {
            presignExpiryMinutes = 5;
        }
    }
}
