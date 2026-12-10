package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.repository.IUserAccountRepository;

@Repository
public class UserAccountRepositoryImpl implements IUserAccountRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<UserAccountEntity> findAll()
	{
		return entityManager.createNamedQuery("UserAccountEntity.findAll", UserAccountEntity.class).getResultList();
	}

	@Override
	public Optional<UserAccountEntity> findById(Long id)
	{
		return entityManager.createNamedQuery("UserAccountEntity.findById", UserAccountEntity.class).setParameter("id", id).getResultStream().findFirst();
	}

	@Override
	public long countAll()
	{
		return entityManager.createNamedQuery("UserAccountEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public Optional<UserAccountEntity> findByEmail(String email)
	{
		return entityManager.createNamedQuery("UserAccountEntity.findByEmail", UserAccountEntity.class).setParameter("email", email).getResultStream()
				.findFirst();
	}

	@Override
	public Optional<UserAccountEntity> findByUsername(String username)
	{
		return entityManager.createNamedQuery("UserAccountEntity.findByUsername", UserAccountEntity.class).setParameter("username", username).getResultStream()
				.findFirst();
	}

	@Override
	public List<UserAccountEntity> findByInstitutionId(Long institutionId)
	{
		return entityManager.createNamedQuery("UserAccountEntity.findByInstitutionId", UserAccountEntity.class).setParameter("institutionId", institutionId)
				.getResultList();
	}

	@Override
	public List<UserAccountEntity> findByRoleId(Long roleId)
	{
		return entityManager.createNamedQuery("UserAccountEntity.findByRoleId", UserAccountEntity.class).setParameter("roleId", roleId).getResultList();
	}

	@Override
	public UserAccountEntity save(UserAccountEntity entity)
	{
		entityManager.persist(entity);
		return entity;
	}

	@Override
	public UserAccountEntity update(UserAccountEntity entity)
	{
		return entityManager.merge(entity);
	}

	@Override
	public void delete(UserAccountEntity entity)
	{
		UserAccountEntity managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
		entityManager.remove(managed);
	}
	
	@Override
	public Optional<UserAccountEntity> findByNuit(String nuit) {
	    return entityManager.createNamedQuery("UserAccountEntity.findByNuit", UserAccountEntity.class)
	            .setParameter("nuit", nuit)
	            .getResultStream()
	            .findFirst();
	}
	
}