package ru.sdevo09.studyhub_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.sdevo09.studyhub_backend.repository.UserRepository;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
public class ImageStorageService {
    private S3Client s3Client;
    private UserRepository userRepository;
    private String bucket;
    private String endpoint;

    public ImageStorageService(S3Client s3Client, UserRepository userRepository,
                               @Value("${rustfs.bucket-name}") String bucket,
                               @Value("${rustfs.endpoint}") String endpoint) {
        this.endpoint = endpoint;
        this.bucket = bucket;
        this.s3Client = s3Client;
        this.userRepository = userRepository;
    }

    public void saveImage(int userId, MultipartFile file) {
        String name = file.getOriginalFilename();
        String extension = name.substring(name.lastIndexOf('.'));
        IO.println("extension" + extension);

        try {
            String key = Integer.toString(userId);
            s3Client.putObject(
                    PutObjectRequest.builder().bucket(bucket).key(key + extension).build(),
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );
            userRepository.saveProfilePictureUrl(userId, "%s/%s/%s%s".formatted(endpoint, bucket, key, extension));
        } catch (IOException e) {
            throw new RuntimeException("Error uploading file");
        }
    }
}
