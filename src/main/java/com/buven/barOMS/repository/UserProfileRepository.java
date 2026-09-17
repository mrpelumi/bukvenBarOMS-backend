package com.buven.barOMS.repository;

import com.buven.barOMS.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByOwnerId(String ownerId);

    Optional<UserProfile> findByEmailIgnoreCase(String email);
}
