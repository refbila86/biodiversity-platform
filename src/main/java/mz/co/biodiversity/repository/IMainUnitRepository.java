package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.MainUnitEntity;

public interface IMainUnitRepository
{
	MainUnitEntity save(MainUnitEntity entity);

	MainUnitEntity update(MainUnitEntity entity);

	Optional<MainUnitEntity> findById(Long id);

	List<MainUnitEntity> findAllActive();

	List<MainUnitEntity> findAllIncludingDeleted();

	Optional<MainUnitEntity> findByCode(String code);

	List<MainUnitEntity> findBySector(Long sectorId);

	List<MainUnitEntity> findByStatus(MainUnitEntity.Status status);

	List<MainUnitEntity> search(String term);

	long countActive();

	boolean existsByCode(String code, Long excludeId);

	void softDelete(Long id, String deletedBy, String reason);

	void hardDelete(Long id);
}