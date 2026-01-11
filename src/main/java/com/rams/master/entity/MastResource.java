package com.rams.master.entity;

import java.time.OffsetDateTime;

import com.rams.enums.Status;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "mast_resource")
@Getter
@Setter
public class MastResource {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Status status;

	/* 🔹 1 Location = 1 Resource */
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "location_id", nullable = false, unique = true)
	private MastLocation mastLocation;

	/* 🔹 ResourceType */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resource_type_id", nullable = false)
	private MastResourceType resourceType;

	// Audit
	@Column(nullable = false, updatable = false)
	private OffsetDateTime createdAt = OffsetDateTime.now();

	@Column(nullable = false)
	private OffsetDateTime updatedAt = OffsetDateTime.now();

	private Long createdBy;
	private Long updatedBy;

	// Soft delete
	private Boolean deleted = false;
	private OffsetDateTime deletedAt;
	private Long deletedBy;

	@PreUpdate
	public void onUpdate() {
		this.updatedAt = OffsetDateTime.now();
	}
}
