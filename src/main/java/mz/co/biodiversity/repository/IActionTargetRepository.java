package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.ActionTargetEntity;

public interface IActionTargetRepository
{
	List<ActionTargetEntity> findAllOrdered();

	Optional<ActionTargetEntity> findById(Long id);

	long countAll();

	List<ActionTargetEntity> findByActionId(Long actionId);

	List<ActionTargetEntity> findByTargetId(Long targetId);

	ActionTargetEntity save(ActionTargetEntity entity);

	void deleteById(Long id);
}