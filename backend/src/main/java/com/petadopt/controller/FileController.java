package com.petadopt.controller;

import com.petadopt.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/files")
@Tag(name = "File Management", description = "File upload and download endpoints")
@Slf4j
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload file")
    public ResponseEntity<?> uploadFile(
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "uploads") String folder) {
        try {
            log.info("Uploading file: {} to folder: {}", file.getOriginalFilename(), folder);
            String filePath = fileService.uploadFile(file, folder);
            String fileUrl = fileService.getFileUrl(filePath);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new FileUploadResponse(filePath, fileUrl));
        } catch (Exception e) {
            log.error("Error uploading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("File upload failed: " + e.getMessage()));
        }
    }

    @GetMapping("/{filename}")
    @Operation(summary = "Download file")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String filename) {
        try {
            log.info("Downloading file: {}", filename);
            InputStream inputStream = fileService.downloadFile(filename);
            byte[] content = IOUtils.toByteArray(inputStream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(content);
        } catch (IOException e) {
            log.error("Error downloading file", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{filename}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete file")
    public ResponseEntity<?> deleteFile(@PathVariable String filename) {
        try {
            log.info("Deleting file: {}", filename);
            fileService.deleteFile(filename);
            return ResponseEntity.ok(new DeleteResponse("File deleted successfully"));
        } catch (Exception e) {
            log.error("Error deleting file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("File deletion failed: " + e.getMessage()));
        }
    }

    public static class FileUploadResponse {
        private String filePath;
        private String fileUrl;

        public FileUploadResponse(String filePath, String fileUrl) {
            this.filePath = filePath;
            this.fileUrl = fileUrl;
        }

        public String getFilePath() {
            return filePath;
        }

        public String getFileUrl() {
            return fileUrl;
        }
    }

    public static class DeleteResponse {
        private String message;

        public DeleteResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public static class ErrorResponse {
        private String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }
    }
}
