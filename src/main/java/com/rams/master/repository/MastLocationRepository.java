package com.rams.master.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rams.enums.Status;
import com.rams.master.entity.MastFloor;
import com.rams.master.entity.MastLocation;

public interface MastLocationRepository extends JpaRepository<MastLocation, Long> {

	Page<MastLocation> findByDeletedFalse(Pageable pageable);

	Optional<MastLocation> findByIdAndDeletedFalse(Long id);

	// Prevent duplicate location name on same floor
	boolean existsByMastFloorIdAndNameAndDeletedFalse(Long floorId, String name);

	// Used for Floor → Location cascade
	List<MastLocation> findByMastFloorAndDeletedFalse(MastFloor floor);

	List<MastLocation> findByMastFloorIdAndDeletedFalse(Long floorId);

	// Used to check if floor has any locations (delete / warning cases)
	boolean existsByMastFloorAndDeletedFalse(MastFloor floor);

	// Used for warning messages
	long countByMastFloorIdAndStatusAndDeletedFalse(Long floorId, Status status);

	List<MastLocation> findByStatusAndDeletedFalse(Status status);
}
