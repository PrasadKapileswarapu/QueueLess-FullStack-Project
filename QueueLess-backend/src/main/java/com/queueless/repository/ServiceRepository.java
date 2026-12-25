package com.queueless.repository;

import com.queueless.model.ServiceItem;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByActiveTrueOrderByName();

    // Locks the row so two requests cannot get the same token at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ServiceItem s where s.id = :id")
    Optional<ServiceItem> lockById(@Param("id") Long id);
}
