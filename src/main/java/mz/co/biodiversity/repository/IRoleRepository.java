package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.RoleEntity;

public interface IRoleRepository
{

	List<RoleEntity> findAll();

	Optional<RoleEntity> findById(Long id);

	long countAll();

	Optional<RoleEntity> findByCode(String code);

	RoleEntity save(RoleEntity entity);

	RoleEntity update(RoleEntity entity);

	void delete(RoleEntity entity);
}