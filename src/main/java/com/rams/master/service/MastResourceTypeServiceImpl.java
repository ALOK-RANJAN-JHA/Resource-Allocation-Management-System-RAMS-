


package com.rams.master.service;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.rams.enums.Status;
import com.rams.master.dto.MastResourceTypeDto;
import com.rams.master.entity.MastResourceType;
import com.rams.master.repository.MastResourceRepository;
import com.rams.master.repository.MastResourceTypeRepository;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MastResourceTypeServiceImpl implements MastResourceTypeService {

	private final MastResourceTypeRepository repo;
	private final SecurityUtil securityUtil;
	private final MastResourceService mastResourceService;
	private final MastResourceRepository resourceRepo;

	@Override
	public Page<MastResourceType> getTypes(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
		return repo.findByDeletedFalse(pageable);
	}

	@Override
	public MastResourceType getById(Long id) {
		return repo.findByIdAndDeletedFalse(id)
				.orElseThrow(() -> new IllegalArgumentException("Resource type not found"));
	}

	@Override
	public String create(MastResourceTypeDto dto) {
		if (repo.existsByNameIgnoreCaseAndDeletedFalse(dto.getName())) {
			throw new IllegalArgumentException("Resource type already exists");
		}

		MastResourceType type = new MastResourceType();
		type.setName(dto.getName().trim());
		type.setDescription(dto.getDescription());
		type.setStatus(dto.getStatus());

		Long userId = securityUtil.getCurrentUserId();
		type.setCreatedBy(userId);
		type.setUpdatedBy(userId);

		repo.save(type);
		return "Resource saved successfully";
	}

	@Override
	public String update(Long id, MastResourceTypeDto dto) {

		MastResourceType type = getById(id);

		Status oldStatus = type.getStatus();
		Status newStatus = dto.getStatus();

		try {
			if (type.getName().equalsIgnoreCase(dto.getName())
					&& repo.existsByNameIgnoreCaseAndDeletedFalse(dto.getName())) {

				type.setName(dto.getName().trim());
				type.setDescription(dto.getDescription());
				type.setStatus(newStatus);
				type.setUpdatedBy(securityUtil.getCurrentUserId());

				repo.save(type);
			} else {
				throw new IllegalArgumentException("Resource type already exists");
			}
		} catch (Exception e) {
			throw new IllegalArgumentException("Resource type already exists");
		}

		// 🔻 ACTIVE → INACTIVE (ALWAYS CASCADE)
		if (oldStatus == Status.ACTIVE && newStatus == Status.INACTIVE) {
			mastResourceService.cascadeInactivateByResourceType(type.getId());
		}

		// 🔺 INACTIVE → ACTIVE (CONDITIONAL CASCADE)
		if (oldStatus == Status.INACTIVE && newStatus == Status.ACTIVE) {
			mastResourceService.cascadeActivateByResourceType(type.getId());
		}

		return "Resource type updated successfully";
	}

	@Override
	public String delete(Long id) {

	    MastResourceType type = getById(id);

	    long activeCount =
	            resourceRepo.countByResourceTypeIdAndStatusAndDeletedFalse(
	                    id, Status.ACTIVE);

	    long inactiveCount =
	            resourceRepo.countByResourceTypeIdAndStatusAndDeletedFalse(
	                    id, Status.INACTIVE);

	    if (activeCount + inactiveCount > 0) {
	        throw new IllegalStateException(
	            "Cannot delete resource type. Resources are mapped to this type."
	        );
	    }

	    type.setDeleted(true);
	    type.setDeletedAt(OffsetDateTime.now());
	    type.setDeletedBy(securityUtil.getCurrentUserId());

	    repo.save(type);

	    return "Resource type deleted successfully";
	}

	@Override
	public List<MastResourceType> getAllActive() {
		return repo.findByStatusAndDeletedFalse(Status.ACTIVE);
	}
}
