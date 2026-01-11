package com.rams.usermanagement.service;

import org.springframework.data.domain.Page;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.rams.usermanagement.dto.UserDto;
import com.rams.usermanagement.entity.User;

public interface UserService extends UserDetailsService {

	/* ---------- LIST ---------- */
	Page<User> getUsers(int page, int size);

	/* ---------- GET BY ID ---------- */
	User getById(Long id);

	/* ---------- CREATE ---------- */
	void create(UserDto dto);

	/* ---------- UPDATE ---------- */
	void update(Long id, UserDto dto);

	/* ---------- DELETE (SOFT) ---------- */
	void delete(Long id);

	/* ---------- VALIDATIONS ---------- */
	boolean emailExists(String email);

	boolean mobileExists(String mobile);
}
