package com.sougata.auth_service.repository;

import com.sougata.auth_service.model.User;
import com.sougata.form_engine.projection.UserProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<UserProjection> findUserById(UUID userId);

    Optional<UserProjection> findUserByEmail(String email);

    Optional<UserProjection> findUserByGoogleId(String googleId);

    List<UserProjection> findUsersByIdIn(List<UUID> ids);

    List<UserProjection> findUsersByEmailIn(List<String> emails);

    List<UserProjection> findUsersByGoogleIdIn(List<String> emails);

}
