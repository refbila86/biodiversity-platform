package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.BiodiversityIndicatorEntity;

public interface IBiodiversityIndicatorRepository
{
	List<BiodiversityIndicatorEntity> findAll();

	List<BiodiversityIndicatorEntity> findAllActive();

	Optional<BiodiversityIndicatorEntity> findById(Long id);

	List<BiodiversityIndicatorEntity> findByProgramId(Long programId);

	BiodiversityIndicatorEntity save(BiodiversityIndicatorEntity entity);

	void deleteById(Long id);
}