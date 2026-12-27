package com.campusdrive.sharing.service;

import com.campusdrive.activity.service.ActivityLogService;
import com.campusdrive.auth.entity.User;
import com.campusdrive.files.entity.FileEntity;
import com.campusdrive.files.repository.FileRepository;
import com.campusdrive.sharing.entity.ShareLink;
import com.campusdrive.sharing.repository.ShareLinkRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ShareLinkService {

    private final ShareLinkRepository shareLinkRepository;
    private final FileRepository fileRepository;
    private final ActivityLogService activityLogService;

    public ShareLinkService(
            ShareLinkRepository shareLinkRepository,
            FileRepository fileRepository,
            ActivityLogService activityLogService) {

        this.shareLinkRepository = shareLinkRepository;
        this.fileRepository = fileRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public ShareLink createShareLink(
            Long fileId, User owner, long expiryHours) {

        FileEntity file = fileRepository
                .findByIdAndOwner(fileId, owner)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "File not found"));

        ShareLink shareLink = new ShareLink();
        shareLink.setFile(file);
        shareLink.setToken(UUID.randomUUID().toString());
        shareLink.setExpiresAt(
                LocalDateTime.now().plusHours(expiryHours));

        ShareLink saved = shareLinkRepository.save(shareLink);

        activityLogService.log(
                owner,
                "SHARE_LINK_CREATED",
                file.getFileName()
        );

        return saved;
    }

    public ShareLink getValidShareLink(String token) {

        ShareLink shareLink = shareLinkRepository
                .findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invalid link"));

        if (!shareLink.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.GONE, "Link expired");
        }

        return shareLink;
    }
}