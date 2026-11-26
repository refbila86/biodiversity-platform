package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.PillarEntity;
import java.util.List;

public interface IPillarRepository
{
	List<PillarEntity> findAll();

	PillarEntity findById(Long id);

	long countAll();

	List<PillarEntity> findByCode(String code);

	List<PillarEntity> findByStatus(String status);

	List<PillarEntity> findByDescription(String description);

	PillarEntity save(PillarEntity entity);

	void deleteById(Long id);
}