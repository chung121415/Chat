package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {

    Optional<Staff> findByEmail(String email);

    
    Optional<Staff> findByAccountId(Integer accountId);

    
    
    @Query("SELECT s FROM Staff s WHERE s.account.role.name != 'Admin'")
    List<Staff> findAllStaffOnly();
}