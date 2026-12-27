package com.campusdrive.files.controller;

import com.campusdrive.auth.entity.User;
import com.campusdrive.files.entity.FileEntity;
import com.campusdrive.files.service.FileService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import com.campusdrive.files.dto.FileResponse;

import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user
    ) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "File is empty"));
        }

        FileEntity saved = fileService.upload(file, user);

        return ResponseEntity.ok(Map.of(
                "message", "File uploaded successfully",
                "fileId", saved.getId(),
                "fileName", saved.getFileName()
        ));
    }
    @GetMapping("/{fileId}/download")
    public ResponseEntity<byte[]> download(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user
    ) {
        FileEntity file = fileService.getOwnedFile(fileId, user);

        byte[] data = fileService.downloadOwned(fileId, user);

        return ResponseEntity.ok()
                .header(
                        "Content-Disposition",
                        org.springframework.http.ContentDisposition.attachment()
                                .filename(file.getFileName())
                                .build()
                                .toString()
                )
                .body(data);
    }
    @GetMapping
    public ResponseEntity<List<FileResponse>> getMyFiles(
            @AuthenticationPrincipal User user) {

        List<FileResponse> files = fileService.getMyFiles(user)
                .stream()
                .map(file -> new FileResponse(
                        file.getId(),
                        file.getFileName(),
                        file.getContentType(),
                        file.getSize(),
                        file.getUploadedAt()
                ))
                .toList();

        return ResponseEntity.ok(files);

    }
    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {

        fileService.deleteFile(fileId, user);

        return ResponseEntity.noContent().build();
    }
}
