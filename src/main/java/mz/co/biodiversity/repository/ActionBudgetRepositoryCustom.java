package mz.co.biodiversity.repository;

import java.util.List;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;

<<<<<<< HEAD
public interface ActionBudgetRepositoryCustom {
   // List<ActionBudgetEntity> findAllOrdered();
    long countAll();
    List<ActionBudgetEntity> findByActionId(Long actionId);
    List<ActionBudgetEntity> findByFundingSourceId(Long fundingSourceId);
=======
public interface ActionBudgetRepositoryCustom
{
	//List<ActionBudgetEntity> findAllOrdered();

	long countAll();

	List<ActionBudgetEntity> findByActionId(Long actionId);

	List<ActionBudgetEntity> findByFundingSourceId(Long fundingSourceId);
>>>>>>> 6225afdb499463efd603654ea66a6bba1759923d
}
