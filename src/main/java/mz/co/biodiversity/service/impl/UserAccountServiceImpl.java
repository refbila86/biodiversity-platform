package mz.co.biodiversity.service.impl;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.repository.IUserAccountRepository;
import mz.co.biodiversity.service.IUserAccountService;

@Service
@Transactional
public class UserAccountServiceImpl implements IUserAccountService
{

	@Autowired
	private IUserAccountRepository userAccountRepository;

	@Override
	@Transactional(readOnly = true)
	public List<UserAccountEntity> findAll()
	{
		return userAccountRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserAccountEntity> findById(Long id)
	{
		return userAccountRepository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public long countAll()
	{
		return userAccountRepository.countAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserAccountEntity> findByEmail(String email)
	{
		return userAccountRepository.findByEmail(email);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserAccountEntity> findByUsername(String username)
	{
		return userAccountRepository.findByUsername(username);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserAccountEntity> findByNuit(String nuit)
	{
		return userAccountRepository.findByNuit(nuit);
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserAccountEntity> findByInstitutionId(Long institutionId)
	{
		return userAccountRepository.findByInstitutionId(institutionId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserAccountEntity> findByRoleId(Long roleId)
	{
		return userAccountRepository.findByRoleId(roleId);
	}

	@Override
	public UserAccountEntity save(UserAccountEntity entity)
	{
		entity.setCreated_at(OffsetDateTime.now());
		entity.setUpdated_at(OffsetDateTime.now());
		return userAccountRepository.save(entity);
	}

	@Override
	public UserAccountEntity update(UserAccountEntity entity)
	{
		entity.setUpdated_at(OffsetDateTime.now());
		return userAccountRepository.update(entity);
	}

	@Override
	public void delete(UserAccountEntity entity)
	{
		userAccountRepository.delete(entity);
	}
}