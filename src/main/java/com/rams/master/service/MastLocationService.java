package com.rams.master.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.rams.master.dto.MastLocationDto;

import com.rams.master.entity.MastLocation;

public interface MastLocationService {

	Page<MastLocation> getLocations(int page, int size);

	MastLocationDto getById(Long id);

	void create(MastLocationDto dto);

	void update(Long id, MastLocationDto dto);

	String delete(Long id);

	long countActiveByFloor(Long floorId);

	List<MastLocation> getAllActive();

}