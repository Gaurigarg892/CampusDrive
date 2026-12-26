package com.campusdrive.auth.repository;

import com.campusdrive.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);//is this email already registed with(retruns trues or false)
    Optional<User> findByEmail(String email);//to bring the complete object registered through this email

}