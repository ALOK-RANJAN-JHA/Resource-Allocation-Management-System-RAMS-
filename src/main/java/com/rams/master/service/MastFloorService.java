package com.rams.master.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.rams.master.dto.MastFloorDto;
import com.rams.master.entity.MastFloor;

public interface MastFloorService {

	Page<MastFloor> getFloors(int page, int size);

	MastFloor getById(Long id);

	void create(MastFloorDto dto);

	void update(Long id, MastFloorDto dto);

	String delete(Long id);

	List<MastFloor> getAllActive();
}
