package com.campusdrive.sharing.controller;

import com.campusdrive.auth.entity.User;
import com.campusdrive.files.entity.FileEntity;
import com.campusdrive.files.storage.StorageService;
import com.campusdrive.sharing.entity.ShareLink;
import com.campusdrive.sharing.service.ShareLinkService;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/share")
public class ShareLinkController {

    private final ShareLinkService shareLinkService;
    private final StorageService storageService;

    public ShareLinkController(
            ShareLinkService shareLinkService,
            StorageService storageService) {
        this.shareLinkService = shareLinkService;
        this.storageService = storageService;
    }

    @PostMapping("/{fileId}")
    public ResponseEntity<?> createLink(
            @PathVariable Long fileId,
            @RequestParam(defaultValue = "24") long expiryHours,
            @AuthenticationPrincipal User owner) {

        if (expiryHours < 1 || expiryHours > 168) {
            return ResponseEntity.badRequest()
                    .body("Expiry must be between 1 and 168 hours");
        }

        ShareLink link = shareLinkService.createShareLink(
                fileId, owner, expiryHours);

        return ResponseEntity.ok(Map.of(
                "token", link.getToken(),
                "expiresAt", link.getExpiresAt()
        ));
    }

    @GetMapping("/{token}")
    public ResponseEntity<ByteArrayResource> downloadSharedFile(
            @PathVariable String token) {

        ShareLink link = shareLinkService.getValidShareLink(token);
        FileEntity file = link.getFile();

        byte[] data = storageService.download(
                file.getStorageKey());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        file.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(file.getFileName())
                                .build().toString())
                .body(new ByteArrayResource(data));
    }
}
