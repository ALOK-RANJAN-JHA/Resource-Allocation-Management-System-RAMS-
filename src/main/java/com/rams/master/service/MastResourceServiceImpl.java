package com.rams.master.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.rams.enums.Status;
import com.rams.master.dto.MastResourceDto;
import com.rams.master.entity.MastLocation;
import com.rams.master.entity.MastResource;
import com.rams.master.entity.MastResourceType;
import com.rams.master.repository.MastLocationRepository;
import com.rams.master.repository.MastResourceRepository;
import com.rams.master.repository.MastResourceTypeRepository;
import com.rams.master.service.MastResourceService;
import com.rams.util.SecurityUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class MastResourceServiceImpl implements MastResourceService {

	private final MastResourceRepository resourceRepo;
	private final MastLocationRepository locationRepo;
	private final MastResourceTypeRepository resourceTypeRepo;
	private final SecurityUtil securityUtil;

	/* ================= LIST ================= */

	@Override
	public Page<MastResource> getResources(int page, int size) {
		return resourceRepo.findByDeletedFalse(PageRequest.of(page, size));
	}

	@Override
	public Page<MastResource> filterForBooking(Status status, Long resourceTypeId, Long floorId, int page, int size) {

		return resourceRepo.filterResources(status, resourceTypeId, floorId, PageRequest.of(page, size));
	}

	/* ================= GET ================= */

	@Override
	public MastResource getById(Long id) {
		return resourceRepo.findByIdAndDeletedFalse(id)
				.orElseThrow(() -> new IllegalArgumentException("Resource not found"));
	}

	/* ================= CREATE ================= */

	@Override
	public void create(MastResourceDto dto) {

		MastLocation location = locationRepo.findByIdAndDeletedFalse(dto.getLocationId())
				.orElseThrow(() -> new IllegalArgumentException("Location not found"));

		MastResourceType resourceType = resourceTypeRepo.findByIdAndDeletedFalse(dto.getResourceTypeId())
				.orElseThrow(() -> new IllegalArgumentException("Resource type not found"));

		// 🚫 One location → one resource
//        if (resourceRepo.existsByMastLocationAndDeletedFalse(location)) {
//            throw new IllegalStateException("Resource already exists for this location");
//        }

//        i am using this method instead of if statement because Soft-deleted rows still exist in the table 
//        and i am using Unique constraints for location that means DO NOT ignore deleted rows
//        so when i try to insert again that location on resource table then at that time i am getting an error 
//        new method i am using --If a resource already exists for a location (even deleted),update it instead of creating a new row

		Optional<MastResource> existing = resourceRepo.findByMastLocation(location);

		if (existing.isPresent()) {

			MastResource resource = existing.get();

			if (Boolean.TRUE.equals(resource.getDeleted())) {
				// 🔁 Revive soft-deleted resource
				resource.setDeleted(false);
				resource.setDeletedAt(null);
				resource.setDeletedBy(null);
				resource.setDescription(dto.getDescription());
				resource.setResourceType(resourceType);
				resource.setStatus(dto.getStatus());
				resource.setUpdatedBy(securityUtil.getCurrentUserId());

				resourceRepo.save(resource);
				return;
			} else {
				throw new IllegalStateException("Resource already exists for this location");
			}
		}

		MastResource resource = new MastResource();
		resource.setDescription(dto.getDescription());
		resource.setMastLocation(location);
		resource.setResourceType(resourceType);
		resource.setStatus(dto.getStatus());
		resource.setCreatedBy(securityUtil.getCurrentUserId());
		resource.setUpdatedBy(securityUtil.getCurrentUserId());

		resourceRepo.save(resource);
	}

	/* ================= UPDATE ================= */

	@Override
	public void update(Long id, MastResourceDto dto) {

		MastResource resource = getById(id);

		MastLocation newLocation = locationRepo.findByIdAndDeletedFalse(dto.getLocationId())
				.orElseThrow(() -> new IllegalArgumentException("Location not found"));

		MastResourceType newType = resourceTypeRepo.findByIdAndDeletedFalse(dto.getResourceTypeId())
				.orElseThrow(() -> new IllegalArgumentException("Resource type not found"));

		// 🚫 Prevent duplicate resource for location (1 ↔ 1 rule)
		resourceRepo.findByMastLocationAndDeletedFalse(newLocation).ifPresent(existing -> {
			if (!existing.getId().equals(resource.getId())) {
				throw new IllegalStateException("Another resource already exists for this location");
			}
		});

		// Validation: ACTIVE only if both parents ACTIVE
		if (dto.getStatus() == Status.ACTIVE) {

			if (newLocation.getStatus() == Status.INACTIVE) {
				throw new IllegalStateException("Cannot activate resource. Location is inactive.");
			}

			if (newType.getStatus() == Status.INACTIVE) {
				throw new IllegalStateException("Cannot activate resource. Resource type is inactive.");
			}
		}

		// ✅ UPDATE ALL FIELDS
		resource.setDescription(dto.getDescription());
		resource.setStatus(dto.getStatus());
		resource.setMastLocation(newLocation);
		resource.setResourceType(newType);
		resource.setUpdatedBy(securityUtil.getCurrentUserId());

		resourceRepo.save(resource);
	}

	/* ================= DELETE ================= */

	@Override
	public String delete(Long id) {

		MastResource resource = getById(id);

		resource.setDeleted(true);
		resource.setDeletedAt(OffsetDateTime.now());
		resource.setDeletedBy(securityUtil.getCurrentUserId());

		resourceRepo.save(resource);

		return "Resource deleted successfully";
	}

	@Override
	public void cascadeInactivateByLocation(Long locationId) {

		MastLocation location = locationRepo.findByIdAndDeletedFalse(locationId)
				.orElseThrow(() -> new IllegalArgumentException("Location not found"));

		resourceRepo.findByMastLocationAndDeletedFalse(location).ifPresent(resource -> {
			if (resource.getStatus() == Status.ACTIVE) {
				resource.setStatus(Status.INACTIVE);
				resource.setUpdatedBy(securityUtil.getCurrentUserId());
				resourceRepo.save(resource);
			}
		});
	}

	@Override
	public void cascadeInactivateByResourceType(Long resourceTypeId) {

		MastResourceType type = resourceTypeRepo.findByIdAndDeletedFalse(resourceTypeId)
				.orElseThrow(() -> new IllegalArgumentException("Resource type not found"));

		List<MastResource> resources = resourceRepo.findByResourceTypeAndDeletedFalseAndStatus(type, Status.ACTIVE);

		for (MastResource r : resources) {
			r.setStatus(Status.INACTIVE);
			r.setUpdatedBy(securityUtil.getCurrentUserId());
		}

		resourceRepo.saveAll(resources);
	}

	@Override
	public void cascadeActivateByLocation(Long locationId) {

		MastLocation location = locationRepo.findByIdAndDeletedFalse(locationId)
				.orElseThrow(() -> new IllegalArgumentException("Location not found"));

		resourceRepo.findByMastLocationAndDeletedFalse(location).ifPresent(resource -> {
			if (resource.getResourceType().getStatus() == Status.ACTIVE) {
				resource.setStatus(Status.ACTIVE);
				resource.setUpdatedBy(securityUtil.getCurrentUserId());
				resourceRepo.save(resource);
			}
		});
	}

	@Override
	public void cascadeActivateByResourceType(Long resourceTypeId) {

		MastResourceType type = resourceTypeRepo.findByIdAndDeletedFalse(resourceTypeId)
				.orElseThrow(() -> new IllegalArgumentException("Resource type not found"));

		List<MastResource> resources = resourceRepo.findByResourceTypeAndDeletedFalse(type);

		for (MastResource r : resources) {
			if (r.getMastLocation().getStatus() == Status.ACTIVE) {
				r.setStatus(Status.ACTIVE);
				r.setUpdatedBy(securityUtil.getCurrentUserId());
			}
		}

		resourceRepo.saveAll(resources);
	}

	@Override
	public long countActiveByLocation(Long locationId) {
		return resourceRepo.findByMastLocationIdAndDeletedFalseAndStatus(locationId, Status.ACTIVE).isPresent() ? 1 : 0;
	}

	@Override
	public long countActiveByResourceType(Long resourceTypeId) {
		return resourceRepo.countByResourceTypeIdAndStatusAndDeletedFalse(resourceTypeId, Status.ACTIVE);
	}

}
