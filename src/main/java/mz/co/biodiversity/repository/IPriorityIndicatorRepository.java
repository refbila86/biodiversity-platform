package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.PriorityIndicatorEntity;

public interface IPriorityIndicatorRepository
{
	List<PriorityIndicatorEntity> findAll();

	List<PriorityIndicatorEntity> findAllActive();

	Optional<PriorityIndicatorEntity> findById(Long id);

	PriorityIndicatorEntity save(PriorityIndicatorEntity entity);

	void deleteById(Long id);
}