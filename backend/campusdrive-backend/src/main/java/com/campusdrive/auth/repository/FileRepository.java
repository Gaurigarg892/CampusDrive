package com.campusdrive.files.repository;

import com.campusdrive.files.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import com.campusdrive.auth.entity.User;
import java.util.Optional;
import java.util.List;

public interface FileRepository extends JpaRepository<FileEntity, Long> {
    Optional<FileEntity> findByIdAndOwner(Long id, User owner);
    List<FileEntity> findByOwner(User owner);
}