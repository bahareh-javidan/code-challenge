package com.example.demo.repository;

import com.example.demo.entity.OptOutEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptOutRepository extends JpaRepository<OptOutEntity, Long> {

    boolean existsByPhoneNumber(String phoneNumber);
}
