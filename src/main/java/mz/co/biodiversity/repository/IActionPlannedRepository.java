package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.ActionPlannedEntity;

public interface IActionPlannedRepository
{
	List<ActionPlannedEntity> findAll();

	Optional<ActionPlannedEntity> findById(Long id);

	List<ActionPlannedEntity> findByAction(Long actionId);

	Optional<ActionPlannedEntity> findByActionAndTarget(Long actionId, Long targetId);

	ActionPlannedEntity save(ActionPlannedEntity entity);

	void delete(Long id);
	
	List<ActionPlannedEntity> findByActionId(Long actionId);

	long countAll();
}