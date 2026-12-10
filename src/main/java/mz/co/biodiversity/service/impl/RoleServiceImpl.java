package mz.co.biodiversity.service.impl;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.repository.IRoleRepository;
import mz.co.biodiversity.service.IRoleService;

@Service
@Transactional
public class RoleServiceImpl implements IRoleService
{

	@Autowired
	private IRoleRepository roleRepository;

	@Override
	@Transactional(readOnly = true)
	public List<RoleEntity> findAll()
	{
		return roleRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<RoleEntity> findById(Long id)
	{
		return roleRepository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public long countAll()
	{
		return roleRepository.countAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<RoleEntity> findByCode(String code)
	{
		return roleRepository.findByCode(code);
	}

	@Override
	public RoleEntity save(RoleEntity entity)
	{
		if (entity.getActive() == null)
		{
			entity.setActive(true);
		}
		entity.setCreated_at(OffsetDateTime.now());
		entity.setUpdated_at(OffsetDateTime.now());
		return roleRepository.save(entity);
	}

	@Override
	public RoleEntity update(RoleEntity entity)
	{
		entity.setUpdated_at(OffsetDateTime.now());
		return roleRepository.update(entity);
	}

	@Override
	public void delete(RoleEntity entity)
	{
		roleRepository.delete(entity);
	}

	@Override
	public void ensureDefaultRoles()
	{
		createIfNotExists("ADMINISTRADOR", "Administrador", "Gere configuração, contas, listas e parâmetros");
		createIfNotExists("EDITOR_INSTITUCIONAL", "Editor institucional", "Regista e actualiza os dados da sua instituição");
		createIfNotExists("VALIDADOR", "Validador", "Revê e valida dados submetidos");
		createIfNotExists("VISUALIZADOR_TECNICO", "Visualizador técnico", "Consulta dados e relatórios com detalhe técnico");
		createIfNotExists("DECISOR", "Decisor", "Consulta painéis e relatórios para decisão");
	}

	private void createIfNotExists(String code, String name, String description)
	{
		Optional<RoleEntity> existing = roleRepository.findByCode(code);
		if (existing.isPresent())
		{
			return;
		}
		RoleEntity role = new RoleEntity();
		role.setCode(code);
		role.setName(name);
		role.setDescription(description);
		role.setActive(true);
		role.setCreated_at(OffsetDateTime.now());
		role.setUpdated_at(OffsetDateTime.now());
		roleRepository.save(role);
	}
}