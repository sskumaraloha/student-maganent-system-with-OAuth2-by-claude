package com.studentmgmt.service;

import com.studentmgmt.dto.response.FileResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    FileResponse storeFile(MultipartFile file, String subDirectory);

    Resource loadFileAsResource(String fileName);

    void deleteFile(String fileName);
}
