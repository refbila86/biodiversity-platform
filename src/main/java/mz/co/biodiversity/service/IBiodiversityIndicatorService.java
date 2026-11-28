package mz.co.biodiversity.service;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.BiodiversityIndicatorEntity;

public interface IBiodiversityIndicatorService
{
	List<BiodiversityIndicatorEntity> findAll();

	List<BiodiversityIndicatorEntity> findAllActive();

	Optional<BiodiversityIndicatorEntity> findById(Long id);

	List<BiodiversityIndicatorEntity> findByProgramId(Long programId);

	BiodiversityIndicatorEntity save(BiodiversityIndicatorEntity entity);

	void deleteById(Long id);
}