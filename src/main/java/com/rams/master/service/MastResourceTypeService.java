package com.rams.master.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.rams.master.dto.MastResourceTypeDto;
import com.rams.master.entity.MastResourceType;

public interface MastResourceTypeService {

	Page<MastResourceType> getTypes(int page, int size);

	MastResourceType getById(Long id);

	String create(MastResourceTypeDto dto);

	String update(Long id, MastResourceTypeDto dto);

	String delete(Long id);

	List<MastResourceType> getAllActive();
}
