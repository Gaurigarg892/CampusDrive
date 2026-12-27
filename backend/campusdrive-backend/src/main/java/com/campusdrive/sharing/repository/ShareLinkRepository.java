package com.campusdrive.sharing.repository;

import com.campusdrive.files.entity.FileEntity;
import com.campusdrive.sharing.entity.ShareLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShareLinkRepository
        extends JpaRepository<ShareLink, Long> {

    Optional<ShareLink> findByToken(String token);

    void deleteByFile(FileEntity file);
}