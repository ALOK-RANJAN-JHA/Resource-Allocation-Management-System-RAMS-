package com.rams.master.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rams.enums.Status;
import com.rams.master.entity.MastResourceType;

public interface MastResourceTypeRepository extends JpaRepository<MastResourceType, Long> {

	Optional<MastResourceType> findByIdAndDeletedFalse(Long id);

	Page<MastResourceType> findByDeletedFalse(Pageable pageable);

	boolean existsByNameIgnoreCaseAndDeletedFalse(String name);

	List<MastResourceType> findByStatusAndDeletedFalse(Status status);
}
