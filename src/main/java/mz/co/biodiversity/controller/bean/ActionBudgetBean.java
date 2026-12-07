package mz.co.biodiversity.controller.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.util.List;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.service.IActionBudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("session")
public class ActionBudgetBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private IActionBudgetService service;

	private List<ActionBudgetEntity> items;
	private ActionBudgetEntity selected;
	private long totalCount;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = service.findAll();
		totalCount = items.size();
		if (selected == null)
		{
			selected = new ActionBudgetEntity();
		}
	}

	public void loadByAction(Long actionId)
	{
		items = service.findByActionId(actionId);
		totalCount = items.size();
	}

	public void prepareNew()
	{
		selected = new ActionBudgetEntity();
	}

	public void prepareEdit(ActionBudgetEntity entity)
	{
		selected = entity;
	}

	public void save()
	{
		service.save(selected);
		load();
		addMessage("Orçamento da acção gravado com sucesso.");
	}

	public void delete(Long id)
	{
		service.delete(id);
		load();
		addMessage("Orçamento da acção removido com sucesso.");
	}

	private void addMessage(String message)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
	}

	public List<ActionBudgetEntity> getItems()
	{
		return items;
	}

	public void setItems(List<ActionBudgetEntity> items)
	{
		this.items = items;
	}

	public ActionBudgetEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ActionBudgetEntity selected)
	{
		this.selected = selected;
	}

	public long getTotalCount()
	{
		return totalCount;
	}
}