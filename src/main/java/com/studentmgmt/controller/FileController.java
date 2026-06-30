package com.studentmgmt.controller;

import com.studentmgmt.common.ApiResponse;
import com.studentmgmt.constant.AppConstants;
import com.studentmgmt.dto.response.FileResponse;
import com.studentmgmt.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(AppConstants.FILE_PATH)
@RequiredArgsConstructor
@Tag(name = "Files", description = "File upload and download endpoints")
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload/profile-image")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload profile image")
    public ResponseEntity<ApiResponse<FileResponse>> uploadProfileImage(
            @RequestParam("file") MultipartFile file) {
        FileResponse response = fileStorageService.storeFile(file, "profile-images");
        return ResponseEntity.ok(ApiResponse.success("Profile image uploaded successfully", response));
    }

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload file")
    public ResponseEntity<ApiResponse<FileResponse>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "directory", defaultValue = "uploads") String directory) {
        FileResponse response = fileStorageService.storeFile(file, directory);
        return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", response));
    }

    @GetMapping("/download/**")
    @Operation(summary = "Download file")
    public ResponseEntity<Resource> downloadFile(HttpServletRequest request) {
        String filePath = request.getRequestURI().substring(request.getContextPath().length() +
                AppConstants.FILE_PATH.length() + "/download/".length());

        Resource resource = fileStorageService.loadFileAsResource(filePath);

        String contentType = "application/octet-stream";
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ignored) {}

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{fileName}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Delete file")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable String fileName) {
        fileStorageService.deleteFile(fileName);
        return ResponseEntity.ok(ApiResponse.success("File deleted successfully"));
    }
}
