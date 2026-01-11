package com.rams.master.service;

import org.springframework.data.domain.Page;

import com.rams.enums.Status;
import com.rams.master.dto.MastResourceDto;
import com.rams.master.entity.MastResource;

public interface MastResourceService {

	/* ---------- LIST ---------- */
	Page<MastResource> getResources(int page, int size);

	Page<MastResource> filterForBooking(Status status, Long resourceTypeId, Long floorId, int page, int size);

	/* ---------- GET ---------- */
	MastResource getById(Long id);

	/* ---------- CREATE ---------- */
	void create(MastResourceDto dto);

	/* ---------- UPDATE ---------- */
	void update(Long id, MastResourceDto dto);

	/* ---------- DELETE (SOFT) ---------- */
	String delete(Long id);

	/* ---------- STATUS CASCADE ---------- */
	void cascadeInactivateByLocation(Long locationId);

	void cascadeInactivateByResourceType(Long resourceTypeId);

	void cascadeActivateByLocation(Long locationId);

	void cascadeActivateByResourceType(Long resourceTypeId);

	long countActiveByLocation(Long locationId);

	long countActiveByResourceType(Long resourceTypeId);
}
