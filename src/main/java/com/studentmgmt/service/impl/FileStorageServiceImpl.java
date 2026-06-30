package com.studentmgmt.service.impl;

import com.studentmgmt.config.ApplicationProperties;
import com.studentmgmt.constant.AppConstants;
import com.studentmgmt.dto.response.FileResponse;
import com.studentmgmt.exception.FileStorageException;
import com.studentmgmt.service.FileStorageService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    private final ApplicationProperties applicationProperties;
    private Path fileStorageLocation;

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(applicationProperties.getFileStorage().getUploadDir())
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (IOException ex) {
            throw new FileStorageException("Could not create the directory for file upload", ex);
        }
    }

    @Override
    public FileResponse storeFile(MultipartFile file, String subDirectory) {
        validateFile(file);

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = getFileExtension(originalFileName);
        String storedFileName = UUID.randomUUID() + "." + extension;

        Path targetLocation = resolveTargetLocation(subDirectory, storedFileName);

        try {
            Files.createDirectories(targetLocation.getParent());
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + originalFileName, ex);
        }

        String relativePath = subDirectory != null ? subDirectory + "/" + storedFileName : storedFileName;
        String downloadUrl = buildDownloadUrl(relativePath);

        log.info("File stored: {}", storedFileName);
        return FileResponse.builder()
                .fileName(storedFileName)
                .originalFileName(originalFileName)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .downloadUrl(downloadUrl)
                .build();
    }

    @Override
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            if (!filePath.startsWith(this.fileStorageLocation)) {
                throw new FileStorageException("Invalid file path detected");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new FileStorageException("File not found: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("File not found: " + fileName, ex);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            if (!filePath.startsWith(this.fileStorageLocation)) {
                throw new FileStorageException("Invalid file path detected");
            }
            Files.deleteIfExists(filePath);
            log.info("File deleted: {}", fileName);
        } catch (IOException ex) {
            throw new FileStorageException("Could not delete file: " + fileName, ex);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileStorageException("Cannot store empty file");
        }
        if (file.getSize() > AppConstants.MB_5) {
            throw new FileStorageException("File size exceeds maximum allowed limit of 5MB");
        }
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (originalFileName.contains("..")) {
            throw new FileStorageException("Invalid filename: " + originalFileName);
        }
        String extension = getFileExtension(originalFileName).toLowerCase();
        if (!Arrays.asList(AppConstants.ALLOWED_FILE_EXTENSIONS).contains(extension)) {
            throw new FileStorageException("File type not allowed. Allowed types: jpg, jpeg, png, pdf");
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new FileStorageException("File must have an extension");
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }

    private Path resolveTargetLocation(String subDirectory, String fileName) {
        if (subDirectory != null && !subDirectory.isBlank()) {
            return this.fileStorageLocation.resolve(subDirectory).resolve(fileName).normalize();
        }
        return this.fileStorageLocation.resolve(fileName).normalize();
    }

    private String buildDownloadUrl(String relativePath) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/files/download/")
                .path(relativePath)
                .toUriString();
    }
}
