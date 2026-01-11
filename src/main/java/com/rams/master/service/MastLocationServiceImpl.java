package com.rams.master.service;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rams.enums.Status;
import com.rams.master.dto.MastLocationDto;
import com.rams.master.entity.MastFloor;
import com.rams.master.entity.MastLocation;
import com.rams.master.repository.MastFloorRepository;
import com.rams.master.repository.MastLocationRepository;
import com.rams.master.repository.MastResourceRepository;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class MastLocationServiceImpl implements MastLocationService {

	private final MastLocationRepository locationRepo;
	private final MastFloorRepository floorRepo;
	private final MastResourceService mastResourceService;
	private final MastResourceRepository resourceRepo;
	private final SecurityUtil securityUtil;

	@Override
	public Page<MastLocation> getLocations(int page, int size) {
		return locationRepo.findByDeletedFalse(PageRequest.of(page, size));
	}

	@Override
	public MastLocationDto getById(Long id) {
		MastLocation loc = locationRepo.findById(id).orElseThrow(() -> new RuntimeException("Location not found"));

		MastLocationDto dto = new MastLocationDto();
		dto.setId(loc.getId());
		dto.setName(loc.getName());
		dto.setDescription(loc.getDescription());
		dto.setStatus(loc.getStatus());
		dto.setFloorId(loc.getMastFloor().getId());

		return dto;
	}

	@Override
	public void create(MastLocationDto dto) {

		MastFloor floor = floorRepo.findByIdAndStatusAndDeletedFalse(dto.getFloorId(), Status.ACTIVE)
				.orElseThrow(() -> new IllegalArgumentException("Floor is inactive or not found"));

		MastLocation loc = new MastLocation();
		loc.setName(dto.getName());
		loc.setDescription(dto.getDescription());
		loc.setStatus(dto.getStatus());
		loc.setMastFloor(floor);

		try {
			locationRepo.save(loc);
		} catch (DataIntegrityViolationException ex) {
			throw new IllegalArgumentException(dto.getName() + "' already exists for this floor");
		}
	}

	@Override
	public void update(Long id, MastLocationDto dto) {

		MastLocation loc = locationRepo.findByIdAndDeletedFalse(id)
				.orElseThrow(() -> new RuntimeException("Location not found"));

		MastFloor floor = floorRepo.findByIdAndStatusAndDeletedFalse(dto.getFloorId(), Status.ACTIVE)
				.orElseThrow(() -> new IllegalArgumentException("Floor is inactive or not found"));

		Status oldStatus = loc.getStatus();
		Status newStatus = dto.getStatus();

		loc.setName(dto.getName());
		loc.setDescription(dto.getDescription());
		loc.setStatus(newStatus);
		loc.setMastFloor(floor);

		try {
			locationRepo.save(loc);
		} catch (DataIntegrityViolationException ex) {
			throw new IllegalArgumentException("Location '" + dto.getName() + "' already exists for this floor");
		}

		// 🔻 ACTIVE → INACTIVE (ALWAYS CASCADE)
		if (oldStatus == Status.ACTIVE && newStatus == Status.INACTIVE) {
			mastResourceService.cascadeInactivateByLocation(loc.getId());
		}

		// 🔺 INACTIVE → ACTIVE (CONDITIONAL CASCADE)
		if (oldStatus == Status.INACTIVE && newStatus == Status.ACTIVE) {
			mastResourceService.cascadeActivateByLocation(loc.getId());
		}
	}
	@Override
	public String delete(Long id) {

	    MastLocation loc = locationRepo.findByIdAndDeletedFalse(id)
	            .orElseThrow(() -> new IllegalArgumentException("Location not found"));

	    // 🚫 Block delete if resource exists
	    boolean resourceExists =
	            resourceRepo.existsByMastLocationAndDeletedFalse(loc);

	    if (resourceExists) {
	        throw new IllegalStateException(
	            "Cannot delete location. A resource is already mapped to this location."
	        );
	    }

	    loc.setDeleted(true);
	    loc.setDeletedAt(OffsetDateTime.now());
	    loc.setDeletedBy(securityUtil.getCurrentUserId());

	    locationRepo.save(loc);

	    return "Location deleted successfully";
	}


	@Override
	public long countActiveByFloor(Long floorId) {
		return locationRepo.countByMastFloorIdAndStatusAndDeletedFalse(floorId, Status.ACTIVE);
	}

	@Override
	public List<MastLocation> getAllActive() {
		return locationRepo.findByStatusAndDeletedFalse(Status.ACTIVE);
	}

}
