package social.benji.benji_backend_api.storage;

import java.io.InputStream;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.apache.ApacheHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

@Slf4j
@Configuration
class S3StorageConfig {

    @Bean
    ObjectStorage objectStorage(ObjectStorageProperties properties) {
        return new S3ObjectStorage(properties);
    }
}

@Slf4j
class S3ObjectStorage implements ObjectStorage {

    private final S3Client client;
    private final S3Presigner presigner;
    private final ConcurrentHashMap<String, Boolean> verifiedBuckets = new ConcurrentHashMap<>();

    S3ObjectStorage(ObjectStorageProperties properties) {
        StaticCredentialsProvider credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(properties.accessKey(), properties.secretKey()));
        Region region = Region.of(properties.region());
        S3Configuration s3Configuration = S3Configuration.builder()
                .pathStyleAccessEnabled(properties.pathStyleAccessEnabled())
                .build();

        ApacheHttpClient.Builder httpClient = ApacheHttpClient.builder()
                .connectionTimeout(properties.connectionTimeout())
                .socketTimeout(properties.requestTimeout());

        this.client = S3Client.builder()
                .credentialsProvider(credentials)
                .region(region)
                .endpointOverride(java.net.URI.create(properties.endpoint()))
                .serviceConfiguration(s3Configuration)
                .httpClientBuilder(httpClient)
                .build();
        this.presigner = S3Presigner.builder()
                .credentialsProvider(credentials)
                .region(region)
                .endpointOverride(java.net.URI.create(properties.endpoint()))
                .serviceConfiguration(s3Configuration)
                .build();
    }

    @Override
    public StoredObject put(String bucket, String objectKey, InputStream content,
                            long contentLength, String contentType) {
        ensureBucket(bucket);
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .contentLength(contentLength)
                    .contentType(contentType)
                    .build();
            client.putObject(request, RequestBody.fromInputStream(content, contentLength));
            log.debug("Stored object {} in bucket {}", objectKey, bucket);
            return new StoredObject(bucket, objectKey, contentLength, contentType);
        } catch (SdkException e) {
            throw new StorageException("Failed to store object", e);
        }
    }

    @Override
    public String presignedGetUrl(String bucket, String objectKey, Duration expiry) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(expiry)
                    .getObjectRequest(request)
                    .build();
            return presigner.presignGetObject(presignRequest).url().toString();
        } catch (SdkException e) {
            throw new StorageException("Failed to generate access URL", e);
        }
    }

    @Override
    public InputStream download(String bucket, String objectKey) {
        try {
            return client.getObject(GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build());
        } catch (SdkException e) {
            throw new StorageException("Failed to download object", e);
        }
    }

    @Override
    public void delete(String bucket, String objectKey) {
        try {
            client.deleteObject(builder -> builder.bucket(bucket).key(objectKey));
            log.debug("Deleted object {} from bucket {}", objectKey, bucket);
        } catch (SdkException e) {
            throw new StorageException("Failed to delete object", e);
        }
    }

    @Override
    public boolean exists(String bucket, String objectKey) {
        try {
            client.headObject(HeadObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build());
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (software.amazon.awssdk.services.s3.model.S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw new StorageException("Failed to stat object", e);
        } catch (SdkException e) {
            throw new StorageException("Failed to stat object", e);
        }
    }

    private void ensureBucket(String bucket) {
        verifiedBuckets.computeIfAbsent(bucket, b -> {
            try {
                try {
                    client.headBucket(HeadBucketRequest.builder().bucket(b).build());
                } catch (software.amazon.awssdk.services.s3.model.S3Exception e) {
                    if (e.statusCode() == 404) {
                        client.createBucket(CreateBucketRequest.builder().bucket(b).build());
                    } else {
                        throw e;
                    }
                }
                return Boolean.TRUE;
            } catch (SdkException e) {
                throw new StorageException("Failed to ensure bucket " + b, e);
            }
        });
    }

    static class StorageException extends RuntimeException {
        StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
