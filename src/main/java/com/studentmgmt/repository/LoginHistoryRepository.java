package com.studentmgmt.repository;

import com.studentmgmt.entity.LoginHistory;
import com.studentmgmt.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, UUID> {

    Page<LoginHistory> findByUserOrderByLoginTimeDesc(User user, Pageable pageable);

    long countByUserAndSuccessFalse(User user);
}
