package com.sougata.auth_service.repository;

import com.sougata.form_engine.dto.user.UserSummaryDto;
import com.sougata.auth_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByGoogleId(String googleId);

    @Query("""
            select
            new com.sougata.form_engine.dto.user.UserSummaryDto(
                u.id,
                u.userName,
                u.email,
                u.avatarUrl
            )
            from User u
            where u.id = :userId
            """)
    Optional<UserSummaryDto> findUserSummaryById(UUID userId);

    @Query("""
            select
            new com.sougata.form_engine.dto.user.UserSummaryDto(
                u.id,
                u.userName,
                u.email,
                u.avatarUrl
            )
            from User u
            where u.id in :userIds
            """)
    List<UserSummaryDto> findUserSummaries(List<UUID> userIds);
}
