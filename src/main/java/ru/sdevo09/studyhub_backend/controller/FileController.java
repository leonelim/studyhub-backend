package ru.sdevo09.studyhub_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/files")
public class FileController {

    @Autowired
    private S3Client s3Client;

    @Value("${rustfs.bucket-name}")
    private String bucket;

    // Загрузка файла
    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
        String key = file.getOriginalFilename();
        s3Client.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key).build(),
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );
        return "Загружено: " + key;
    }

    // Список всех файлов
    @GetMapping("/list")
    public List<String> list() {
        ListObjectsV2Response response = s3Client.listObjectsV2(
                ListObjectsV2Request.builder().bucket(bucket).build());
        return response.contents().stream()
                .map(S3Object::key)
                .collect(Collectors.toList());
    }

    // Скачивание файла (возвращает содержимое напрямую)
    @GetMapping("/download/{key}")
    public byte[] download(@PathVariable String key) {
        return s3Client.getObjectAsBytes(
                GetObjectRequest.builder().bucket(bucket).key(key).build()
        ).asByteArray();
    }
}
