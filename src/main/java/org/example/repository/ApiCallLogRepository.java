package org.example.repository;

import org.example.model.ApiCallLog;
import org.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface ApiCallLogRepository extends JpaRepository<ApiCallLog, UUID> {

    long countByUserAndTimestampAfter(User user, Instant timestamp);

    @Modifying
    @Query("DELETE FROM ApiCallLog a WHERE a.user = :user AND a.timestamp < :timestamp")
    void deleteByUserAndTimestampBefore(User user, Instant timestamp);
}
