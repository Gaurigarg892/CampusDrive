package com.campusdrive.files.service;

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

    public FileService(
            FileRepository fileRepository,
            StorageService storageService,
            ShareLinkRepository shareLinkRepository
    ) {
        this.fileRepository = fileRepository;
        this.storageService = storageService;
        this.shareLinkRepository = shareLinkRepository;
    }

    public FileEntity upload(MultipartFile file, User owner) {

        String storageKey = storageService.upload(file);

        FileEntity entity = new FileEntity();
        entity.setFileName(file.getOriginalFilename());
        entity.setContentType(file.getContentType());
        entity.setSize(file.getSize());
        entity.setStorageKey(storageKey);
        entity.setOwner(owner);

        return fileRepository.save(entity);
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
    }
}