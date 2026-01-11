package com.rams.master.service;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.rams.enums.Status;
import com.rams.master.dto.MastFloorDto;
import com.rams.master.entity.MastFloor;
import com.rams.master.entity.MastLocation;
import com.rams.master.repository.MastFloorRepository;
import com.rams.master.repository.MastLocationRepository;
import com.rams.util.SecurityUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MastFloorServiceImpl implements MastFloorService {

	private final MastFloorRepository repo;
	private final SecurityUtil securityUtil;
	private final MastLocationRepository locationRepo;
	private final MastResourceService mastResourceService;

	/* ---------------- LIST (PAGINATION) ---------------- */

	@Override
	public Page<MastFloor> getFloors(int page, int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

		return repo.findByDeletedFalse(pageable);
	}

	/* ---------------- GET BY ID ---------------- */

	@Override
	public MastFloor getById(Long id) {
		return repo.findByIdAndDeletedFalse(id).orElseThrow(() -> new IllegalArgumentException("Floor not found"));
	}

	/* ---------------- CREATE ---------------- */

	@Override
	public void create(MastFloorDto dto) {

		MastFloor floor = new MastFloor();
		floor.setName(dto.getName().trim());
		floor.setDescription(dto.getDescription());
		floor.setStatus(dto.getStatus());

		Long userId = securityUtil.getCurrentUserId();
		floor.setCreatedBy(userId);
		floor.setUpdatedBy(userId);

		repo.save(floor);
	}

	/* ---------------- UPDATE ---------------- */

	@Override
	@Transactional
	public void update(Long id, MastFloorDto dto) {

		MastFloor floor = repo.findByIdAndDeletedFalse(id)
				.orElseThrow(() -> new IllegalArgumentException("Floor not found"));

		Status oldStatus = floor.getStatus();
		Status newStatus = dto.getStatus();

		floor.setName(dto.getName().trim());
		floor.setDescription(dto.getDescription());
		floor.setStatus(newStatus);
		floor.setUpdatedBy(securityUtil.getCurrentUserId());

		// 🔻 ONLY ACTIVE → INACTIVE CASCADE
		if (oldStatus == Status.ACTIVE && newStatus == Status.INACTIVE) {

			List<MastLocation> locations = locationRepo.findByMastFloorIdAndDeletedFalse(id);

			for (MastLocation loc : locations) {
				loc.setStatus(Status.INACTIVE);
				loc.setUpdatedBy(securityUtil.getCurrentUserId());
			}

			// 1️⃣ Save all locations first
			locationRepo.saveAll(locations);

			// 2️⃣ Then cascade to resources (1 Location ↔ 1 Resource)
			for (MastLocation loc : locations) {
				mastResourceService.cascadeInactivateByLocation(loc.getId());
			}
		}

		// Explicit save kept (as per your instruction)
		repo.save(floor);
	}

	@Override
	public String delete(Long id) {

		try {
			MastFloor mstFloor = repo.findByIdAndDeletedFalse(id)
					.orElseThrow(() -> new IllegalArgumentException("Floor not found"));
			if (mstFloor.getLocations().isEmpty()) {
				mstFloor.setDeleted(true);
				mstFloor.setDeletedBy(securityUtil.getCurrentUserId());
				mstFloor.setDeletedAt(OffsetDateTime.now());
				repo.save(mstFloor);

			} else {
				throw new IllegalStateException("Cannot delete floor. Locations exist under this floor.");
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw new IllegalStateException("Cannot delete floor. Locations exist under this floor.");
		}
		return "Floor delete Succussfully";
	}

	@Override
	public List<MastFloor> getAllActive() {
		return repo.findByStatusAndDeletedFalse(Status.ACTIVE);
	}
}
