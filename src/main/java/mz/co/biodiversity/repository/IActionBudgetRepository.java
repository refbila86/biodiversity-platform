package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;

public interface IActionBudgetRepository
{

	List<ActionBudgetEntity> findAll();

	long countAll();

	Optional<ActionBudgetEntity> findById(Long id);

	List<ActionBudgetEntity> findByActionId(Long actionId);

	List<ActionBudgetEntity> findByFundingSourceId(Long fundingSourceId);

	ActionBudgetEntity save(ActionBudgetEntity entity);

	void delete(Long id);
}