package com.rams.usermanagement.service;

import java.time.OffsetDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.rams.usermanagement.dto.UserDto;
import com.rams.usermanagement.entity.User;
import com.rams.usermanagement.repository.UserRepository;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository repo;
	private final BCryptPasswordEncoder passwordEncoder;
	private final SecurityUtil securityUtil;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

		User user = repo.findByEmailAndDeletedFalse(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
				.password(user.getPasswordHash()).roles(user.getRole().name()).disabled(!user.isActive()).build();
	}

	/* ================= LIST ================= */

	@Override
	public Page<User> getUsers(int page, int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

		return repo.findByDeletedFalse(pageable);
	}

	/* ================= GET BY ID ================= */

	@Override
	public User getById(Long id) {
		return repo.findByIdAndDeletedFalse(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
	}

	/* ================= CREATE ================= */

	@Override
	public void create(UserDto dto) {

		// 🔒 Duplicate checks
		if (emailExists(dto.getEmail())) {
			throw new IllegalArgumentException("Email already exists");
		}

		if (mobileExists(dto.getMobileNumber())) {
			throw new IllegalArgumentException("Mobile number already exists");
		}

		User user = new User();
		user.setFullName(dto.getFullName().trim());
		user.setEmail(dto.getEmail().trim());
		user.setMobileNumber(dto.getMobileNumber().trim());
		user.setPosition(dto.getPosition().trim());
		user.setRole(dto.getRole());

		if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
			user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
		}

		Long adminId = securityUtil.getCurrentUserId();
		user.setCreatedBy(adminId);
		user.setUpdatedBy(adminId);

		repo.save(user);
	}

	/* ================= UPDATE ================= */

	@Override
	public void update(Long id, UserDto dto) {

		User user = repo.findByIdAndDeletedFalse(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

		// 🔒 Email uniqueness (ignore self)
		if (!user.getEmail().equals(dto.getEmail()) && emailExists(dto.getEmail())) {
			throw new IllegalArgumentException("Email already exists");
		}

		// 🔒 Mobile uniqueness (ignore self)
		if (!user.getMobileNumber().equals(dto.getMobileNumber()) && mobileExists(dto.getMobileNumber())) {
			throw new IllegalArgumentException("Mobile number already exists");
		}

		user.setFullName(dto.getFullName().trim());
		user.setEmail(dto.getEmail().trim());
		user.setMobileNumber(dto.getMobileNumber().trim());
		user.setPosition(dto.getPosition().trim());
		user.setRole(dto.getRole());

		user.setUpdatedBy(securityUtil.getCurrentUserId());

		repo.save(user);
	}

	/* ================= DELETE (SOFT) ================= */

	@Override
	public void delete(Long id) {

		User user = repo.findByIdAndDeletedFalse(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

		user.setDeleted(true);
		user.setDeletedAt(OffsetDateTime.now());
		user.setDeletedBy(securityUtil.getCurrentUserId());

		repo.save(user);
	}

	/* ================= VALIDATIONS ================= */

	@Override
	public boolean emailExists(String email) {
		return repo.existsByEmailAndDeletedFalse(email);
	}

	@Override
	public boolean mobileExists(String mobile) {
		return repo.existsByMobileNumberAndDeletedFalse(mobile);
	}
}
