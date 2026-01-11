package com.rams.usermanagement.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rams.usermanagement.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Page<User> findByDeletedFalse(Pageable pageable);

	boolean existsByEmailAndDeletedFalse(String email);

	boolean existsByMobileNumberAndDeletedFalse(String mobileNumber);

	java.util.Optional<User> findByIdAndDeletedFalse(Long id);

	Optional<User> findByEmailAndDeletedFalse(String email);
}
