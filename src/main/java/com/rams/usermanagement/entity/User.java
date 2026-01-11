package com.rams.usermanagement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.OffsetDateTime;

import com.rams.enums.Role;

@Data
@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String fullName;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false, unique = true)
	private String mobileNumber;

	@Column(nullable = false)
	private String position;

	@Column(nullable = false)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Role role;

	// 🔹 Status (kept as-is)
	@Column(nullable = false)
	private boolean isActive = true;

	// 🔹 Audit
	@Column(nullable = false, updatable = false)
	private OffsetDateTime createdAt = OffsetDateTime.now();

	@Column(nullable = false)
	private OffsetDateTime updatedAt = OffsetDateTime.now();

	private Long createdBy;
	private Long updatedBy;

	// 🔹 Soft delete (NEW – aligned with Floor/Location)
	private Boolean deleted = false;
	private OffsetDateTime deletedAt;
	private Long deletedBy;

	@PreUpdate
	public void onUpdate() {
		this.updatedAt = OffsetDateTime.now();
	}
}
