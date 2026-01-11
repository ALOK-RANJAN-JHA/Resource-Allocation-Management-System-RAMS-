package com.rams.master.entity;

import java.time.OffsetDateTime;

import com.rams.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "mast_location")
@Getter
@Setter
public class MastLocation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "floor_id", nullable = false)
	private MastFloor mastFloor;

	@OneToOne(mappedBy = "mastLocation", fetch = FetchType.LAZY)
	private MastResource resource;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Status status;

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
