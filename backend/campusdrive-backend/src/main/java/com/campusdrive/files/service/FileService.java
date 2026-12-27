package com.campusdrive.files.service;

import com.campusdrive.activity.service.ActivityLogService;
import com.campusdrive.auth.entity.User;
import com.campusdrive.files.entity.FileEntity;
import com.campusdrive.files.repository.FileRepository;
import com.campusdrive.files.storage.StorageService;
import com.campusdrive.sharing.repository.ShareLinkRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FileService {

    private final FileRepository fileRepository;
    private final StorageService storageService;
    private final ShareLinkRepository shareLinkRepository;
    private final ActivityLogService activityLogService;

    public FileService(
            FileRepository fileRepository,
            StorageService storageService,
            ShareLinkRepository shareLinkRepository,
            ActivityLogService activityLogService
    ) {
        this.fileRepository = fileRepository;
        this.storageService = storageService;
        this.shareLinkRepository = shareLinkRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public FileEntity upload(MultipartFile file, User owner) {

        String storageKey = storageService.upload(file);

        FileEntity entity = new FileEntity();
        entity.setFileName(file.getOriginalFilename());
        entity.setContentType(file.getContentType());
        entity.setSize(file.getSize());
        entity.setStorageKey(storageKey);
        entity.setOwner(owner);

        FileEntity savedFile = fileRepository.save(entity);

        activityLogService.log(
                owner,
                "FILE_UPLOADED",
                savedFile.getFileName()
        );

        return savedFile;
    }

    public FileEntity getOwnedFile(Long fileId, User owner) {

        return fileRepository.findByIdAndOwner(fileId, owner)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "File not found"
                ));
    }

    public byte[] download(FileEntity file) {
        return storageService.download(file.getStorageKey());
    }

    @Transactional
    public byte[] downloadOwned(Long fileId, User owner) {

        FileEntity file = getOwnedFile(fileId, owner);

        byte[] content = download(file);

        activityLogService.log(
                owner,
                "FILE_DOWNLOADED",
                file.getFileName()
        );

        return content;
    }

    public List<FileEntity> getMyFiles(User owner) {
        return fileRepository.findByOwner(owner);
    }

    @Transactional
    public void deleteFile(Long fileId, User owner) {

        FileEntity file = getOwnedFile(fileId, owner);

        shareLinkRepository.deleteByFile(file);

        fileRepository.delete(file);
        fileRepository.flush();

        storageService.delete(file.getStorageKey());

        activityLogService.log(
                owner,
                "FILE_DELETED",
                file.getFileName()
        );
    }
}