package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.service.IRoleService;

@Component("roleBean")
@Scope("session")
public class RoleBean implements Serializable
{

	private static final long serialVersionUID = 1L;
	private static final String ADMIN_CODE = "ADMINISTRADOR";

	@Autowired
	private IRoleService roleService;

	private List<RoleEntity> roles = new ArrayList<>();
	private RoleEntity selected;
	private long totalRoles;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		try
		{
			roleService.ensureDefaultRoles();
		} catch (Exception e)
		{
			// Não bloqueia a tela se a criação dos perfis padrão falhar
		}
		try
		{
			roles = roleService.findAll();
		} catch (Exception e)
		{
			roles = new ArrayList<>();
		}
		if (roles == null)
		{
			roles = new ArrayList<>();
		}
		totalRoles = roles.size();
		if (selected == null)
		{
			prepareCreate();
		}
	}

	public void prepareCreate()
	{
		selected = new RoleEntity();
		selected.setActive(true);
	}

	public void prepareEdit(RoleEntity role)
	{
		if (role == null)
		{
			prepareCreate();
			return;
		}
		selected = role;
	}

	public void save()
	{
		try
		{
			if (selected == null)
			{
				addError("Nenhum perfil seleccionado.");
				return;
			}

			// Normaliza o código: maiúsculas, sem espaços nas pontas
			String code = selected.getCode() != null ? selected.getCode().trim().toUpperCase() : "";
			String name = selected.getName() != null ? selected.getName().trim() : "";

			if (code.isEmpty())
			{
				addError("O código é obrigatório.");
				return;
			}
			if (name.isEmpty())
			{
				addError("O nome é obrigatório.");
				return;
			}

			selected.setCode(code);
			selected.setName(name);
			if (selected.getActive() == null)
			{
				selected.setActive(true);
			}

			// Não deixa criar código duplicado
			for (RoleEntity r : roles)
			{
				if (r == null || r.getCode() == null)
					continue;
				boolean mesmoCodigo = code.equalsIgnoreCase(r.getCode().trim());
				boolean outroRegisto = selected.getId() == null || !selected.getId().equals(r.getId());
				if (mesmoCodigo && outroRegisto)
				{
					addError("Já existe um perfil com o código " + code + ".");
					return;
				}
			}

			// Não deixa inactivar o Administrador pelo diálogo
			if (isAdminRole(selected) && Boolean.FALSE.equals(selected.getActive()))
			{
				addError("O perfil Administrador não pode ser inactivado.");
				selected.setActive(true);
				return;
			}

			if (selected.getId() == null)
			{
				roleService.save(selected);
				addMessage("Perfil criado com sucesso.");
			} else
			{
				roleService.update(selected);
				addMessage("Perfil actualizado com sucesso.");
			}
			load();
			prepareCreate();
		} catch (Exception e)
		{
			addError("Erro ao gravar perfil: " + e.getMessage());
		}
	}

	public void delete(RoleEntity role)
	{
		try
		{
			if (role == null || role.getId() == null)
			{
				addError("Nenhum perfil seleccionado para remover.");
				return;
			}
			if (isAdminRole(role))
			{
				addError("O perfil Administrador não pode ser removido.");
				return;
			}
			roleService.delete(role);
			addMessage("Perfil removido com sucesso.");
			load();
			prepareCreate();
		} catch (Exception e)
		{
			addError("Erro ao remover perfil: " + e.getMessage());
		}
	}

	public void toggleActive(RoleEntity role)
	{
		try
		{
			if (role == null || role.getId() == null)
			{
				addError("Nenhum perfil seleccionado.");
				return;
			}
			if (isAdminRole(role))
			{
				addError("O perfil Administrador não pode ser inactivado.");
				return;
			}
			role.setActive(role.getActive() == null || !role.getActive());
			roleService.update(role);
			addMessage(role.getActive() ? "Perfil activado com sucesso." : "Perfil inactivado com sucesso.");
			load();
		} catch (Exception e)
		{
			addError("Erro ao actualizar perfil: " + e.getMessage());
		}
	}

	private boolean isAdminRole(RoleEntity role)
	{
		return role != null && role.getCode() != null && ADMIN_CODE.equalsIgnoreCase(role.getCode().trim());
	}

	private void addMessage(String message)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
	}

	private void addError(String message)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
	}

	public List<RoleEntity> getRoles()
	{
		return roles;
	}

	public void setRoles(List<RoleEntity> roles)
	{
		this.roles = roles;
	}

	public RoleEntity getSelected()
	{
		return selected;
	}

	public void setSelected(RoleEntity selected)
	{
		this.selected = selected;
	}

	public long getTotalRoles()
	{
		return totalRoles;
	}

	public void setTotalRoles(long totalRoles)
	{
		this.totalRoles = totalRoles;
	}
}