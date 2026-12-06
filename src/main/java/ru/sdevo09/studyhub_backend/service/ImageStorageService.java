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
        String extension = switch (java.util.Objects.toString(file.getContentType(), "")) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/heic", "image/heif" -> ".heic";
            case "image/gif" -> ".gif";
            case "image/avif" -> ".avif";
            default -> throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        };
        String key = userId + extension;
        try (var stream = file.getInputStream()) {
            s3Client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(file.getContentType()).build(),
                    RequestBody.fromInputStream(stream, file.getSize()));
            userRepository.saveProfilePictureUrl(userId, "/users/pictures/" + key + "?v=" + java.util.UUID.randomUUID());
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public org.springframework.http.ResponseEntity<byte[]> picture(String key) {
        if (!key.matches("[0-9]+[.](jpg|png|webp|heic|gif|avif)"))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        try {
            var image = s3Client.getObjectAsBytes(r -> r.bucket(bucket).key(key));
            return org.springframework.http.ResponseEntity.ok().contentType(
                org.springframework.http.MediaType.parseMediaType(image.response().contentType())).body(image.asByteArray());
        } catch (software.amazon.awssdk.services.s3.model.NoSuchKeyException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        }
    }
}
