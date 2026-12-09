package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionExecutionEntity;
import mz.co.biodiversity.service.IActionExecutionService;

@Component("actionExecutionBean")
@Scope("session")
public class ActionExecutionBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IActionExecutionService service;

	private ActionExecutionEntity selected = new ActionExecutionEntity();
	private Long id;
	private List<ActionExecutionEntity> items;

	public ActionExecutionBean(IActionExecutionService service)
	{
		this.service = service;
	}

	public void load()
	{
		items = null;
		if (id != null)
		{
			selected = service.findById(id).orElse(new ActionExecutionEntity());
		}
	}

	public List<ActionExecutionEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	public String prepareNew()
	{
		id = null;
		selected = new ActionExecutionEntity();
		return "/pages/monitoring/action-execution-include?faces-redirect=true";
	}

	public String prepareEdit(ActionExecutionEntity item)
	{
		id = item.getId();
		return "/pages/monitoring/action-execution-include?faces-redirect=true&id=" + item.getId();
	}

	public String save()
	{
		service.save(selected);
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Execução gravada com sucesso."));
		return "/pages/monitoring/action-execution?faces-redirect=true";
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
	}

	public ActionExecutionEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ActionExecutionEntity selected)
	{
		this.selected = selected;
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}
}