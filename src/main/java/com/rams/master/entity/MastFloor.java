package com.rams.master.entity;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import com.rams.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PreUpdate;
import lombok.Data;

@Entity
@Data
public class MastFloor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Business
	@Column(nullable = false)
	private String name;

	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Status status;

	@OneToMany(mappedBy = "mastFloor", fetch = FetchType.LAZY)
	private List<MastLocation> locations = new ArrayList<>();

	// Audit
	@Column(nullable = false, updatable = false)
	private OffsetDateTime createdAt = OffsetDateTime.now();

	@Column(nullable = false)
	private OffsetDateTime updatedAt = OffsetDateTime.now();

	private Long createdBy;
	private Long updatedBy;

	// Deletion audit
	private Boolean deleted = false;
	private OffsetDateTime deletedAt;
	private Long deletedBy;

	@PreUpdate
	public void onUpdate() {
		this.updatedAt = OffsetDateTime.now();
	}
}
