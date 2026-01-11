package com.rams.master.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rams.enums.Status;
import com.rams.master.entity.MastFloor;

import java.util.List;
import java.util.Optional;

public interface MastFloorRepository extends JpaRepository<MastFloor, Long> {

	// paginated list (non-deleted only)
	Page<MastFloor> findByDeletedFalse(Pageable pageable);

	// single record (non-deleted)
	Optional<MastFloor> findByIdAndDeletedFalse(Long id);

	List<MastFloor> findByStatusAndDeletedFalse(Status status);

	Optional<MastFloor> findByIdAndStatusAndDeletedFalse(Long id, Status status);

}
