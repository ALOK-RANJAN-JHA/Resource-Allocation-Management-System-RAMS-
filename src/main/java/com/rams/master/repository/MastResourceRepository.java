package com.rams.master.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rams.master.entity.MastLocation;
import com.rams.master.entity.MastResource;
import com.rams.master.entity.MastResourceType;
import com.rams.enums.Status;

public interface MastResourceRepository extends JpaRepository<MastResource, Long> {

	/* ================= BASIC ================= */

	Page<MastResource> findByDeletedFalse(Pageable pageable);

	Optional<MastResource> findByIdAndDeletedFalse(Long id);

	/* ================= LOCATION ↔ RESOURCE (1 : 1) ================= */

	// Enforce: one resource per location
	boolean existsByMastLocationAndDeletedFalse(MastLocation mastLocation);

	// Fetch resource by location
	Optional<MastResource> findByMastLocationAndDeletedFalse(MastLocation mastLocation);

	/* ================= RESOURCE TYPE ↔ RESOURCE ================= */

	// ResourceType can have many rooms
	List<MastResource> findByResourceTypeAndDeletedFalseAndStatus(MastResourceType resourceType, Status status);

	List<MastResource> findByResourceTypeAndDeletedFalse(MastResourceType resourceType);

	/* ================= STATUS FILTER ================= */

	Page<MastResource> findByStatusAndDeletedFalse(Status status, Pageable pageable);

	Optional<MastResource> findByMastLocationIdAndDeletedFalseAndStatus(Long locationId, Status active);

	long countByResourceTypeIdAndStatusAndDeletedFalse(Long resourceTypeId, Status active);
	

	Optional<MastResource> findByMastLocation(MastLocation location);

	@Query("""
			    SELECT r FROM MastResource r
			    WHERE r.deleted = false
			      AND (:status IS NULL OR r.status = :status)
			      AND (:resourceTypeId IS NULL OR r.resourceType.id = :resourceTypeId)
			      AND (:floorId IS NULL OR r.mastLocation.mastFloor.id = :floorId)
			""")
	Page<MastResource> filterResources(@Param("status") Status status, @Param("resourceTypeId") Long resourceTypeId,
			@Param("floorId") Long floorId, Pageable pageable);

}
