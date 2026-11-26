package mz.co.biodiversity.service;

import mz.co.biodiversity.model.entity.PillarEntity;
import java.util.List;

public interface IPillarService
{
	List<PillarEntity> findAll();

	PillarEntity findById(Long id);

	long countAll();

	List<PillarEntity> findByCode(String code);

	List<PillarEntity> findByStatus(String status);

	PillarEntity save(PillarEntity entity);

	void deleteById(Long id);
}