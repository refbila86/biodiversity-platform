package mz.co.biodiversity.service;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.UserAccountEntity;

public interface IUserAccountService
{

	List<UserAccountEntity> findAll();

	Optional<UserAccountEntity> findById(Long id);

	long countAll();

	Optional<UserAccountEntity> findByEmail(String email);

	Optional<UserAccountEntity> findByUsername(String username);

	Optional<UserAccountEntity> findByNuit(String nuit);

	List<UserAccountEntity> findByInstitutionId(Long institutionId);

	List<UserAccountEntity> findByRoleId(Long roleId);

	UserAccountEntity save(UserAccountEntity entity);

	UserAccountEntity update(UserAccountEntity entity);

	void delete(UserAccountEntity entity);
}