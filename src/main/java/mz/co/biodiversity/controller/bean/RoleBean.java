package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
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

	@Autowired
	private IRoleService roleService;

	private List<RoleEntity> roles;
	private RoleEntity selected;
	private long totalRoles;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		roleService.ensureDefaultRoles();
		roles = roleService.findAll();
		totalRoles = roleService.countAll();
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
		selected = role;
	}

	public void save()
	{
		try
		{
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
			roleService.delete(role);
			addMessage("Perfil removido com sucesso.");
			load();
		} catch (Exception e)
		{
			addError("Erro ao remover perfil: " + e.getMessage());
		}
	}

	public void toggleActive(RoleEntity role)
	{
		try
		{
			role.setActive(role.getActive() == null || !role.getActive() ? true : false);
			roleService.update(role);
			load();
		} catch (Exception e)
		{
			addError("Erro ao actualizar perfil: " + e.getMessage());
		}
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