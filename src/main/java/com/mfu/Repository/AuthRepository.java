package com.mfu.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mfu.Entity.AuthandAutho;

@Repository
public interface AuthRepository extends JpaRepository<AuthandAutho, Integer> {
    Optional<AuthandAutho> findByUsername(String username);
}
