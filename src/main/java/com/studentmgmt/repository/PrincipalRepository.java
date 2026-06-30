package com.studentmgmt.repository;

import com.studentmgmt.entity.Principal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PrincipalRepository extends JpaRepository<Principal, UUID> {

    Optional<Principal> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}
