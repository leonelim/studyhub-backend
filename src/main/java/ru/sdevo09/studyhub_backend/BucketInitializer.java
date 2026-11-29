package ru.sdevo09.studyhub_backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.S3Exception;


@Component
public class BucketInitializer implements CommandLineRunner {
    public void ensureBucketExists(S3Client s3Client, String bucketName) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            System.out.println("Bucket already exists: " + bucketName);
        } catch (NoSuchBucketException e) {
            System.out.println("Bucket does not exist, creating: " + bucketName);
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            System.out.println("Bucket created successfully: " + bucketName);
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
                System.out.println("Bucket created successfully (via status code check): " + bucketName);
            } else {
                throw new RuntimeException("Failed to check or create bucket: " + e.getMessage(), e);
            }
        }
    }

    private final S3Client s3Client;
    private final String bucketName;

    public BucketInitializer(S3Client s3Client, @Value("${rustfs.bucket-name}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    @Override
    public void run(String... args) {
        ensureBucketExists(s3Client, bucketName);
    }
}
