package com.openrun.domain.store;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StoreRepository extends JpaRepository<Store, Long> {


    @Query("select s from Store s join fetch s.partner where s.status = :status")
    List<Store> findByStatus(@Param("status") StoreStatus status);
}
