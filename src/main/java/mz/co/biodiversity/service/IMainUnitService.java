package mz.co.biodiversity.service;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.MainUnitEntity;

public interface IMainUnitService
{
	MainUnitEntity create(MainUnitEntity entity, String username);

	MainUnitEntity update(Long id, MainUnitEntity data, String username);

	Optional<MainUnitEntity> findById(Long id);

	List<MainUnitEntity> findAllActive();

	List<MainUnitEntity> search(String term);

	List<MainUnitEntity> findBySector(Long sectorId);

	MainUnitEntity activate(Long id, String username);

	MainUnitEntity deactivate(Long id, String username);

	MainUnitEntity archive(Long id, String username);

	void delete(Long id, String username, String reason);
	
	List<MainUnitEntity> searchAll(String term);

	long countActive();
}