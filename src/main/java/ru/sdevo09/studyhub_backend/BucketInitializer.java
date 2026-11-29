package ru.sdevo09.studyhub_backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;


@Component
public class BucketInitializer implements CommandLineRunner {
    private final S3Client s3Client;
    private final String bucketName;

    public void ensureBucketExists(S3Client s3Client, String bucketName) {
        String policyJson = String.format("""
        {
          "Version": "2012-10-17",
          "Statement": [
            {
              "Sid": "PublicReadGetObject",
              "Effect": "Allow",
              "Principal": "*",
              "Action": "s3:GetObject",
              "Resource": "arn:aws:s3:::%s/*"
            }
          ]
        }
        """, bucketName);
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            PutBucketPolicyRequest policyRequest = PutBucketPolicyRequest.builder().policy(policyJson)
                    .bucket(bucketName)
                    .build();
            s3Client.putBucketPolicy(policyRequest);
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            } else {
                throw new RuntimeException("Failed to check or create bucket: " + e.getMessage(), e);
            }
        }
    }

    public BucketInitializer(S3Client s3Client, @Value("${rustfs.bucket-name}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    @Override
    public void run(String... args) {
        ensureBucketExists(s3Client, bucketName);
    }
}
