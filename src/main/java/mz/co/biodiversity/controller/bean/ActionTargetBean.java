package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.ITargetService;

@Component("actionTargetBean")
@Scope("session")
public class ActionTargetBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IActionTargetService service;
	private final IActionService actionService;
	private final ITargetService targetService;

	private ActionTargetEntity selected = new ActionTargetEntity();
	private Long actionId;
	private ActionEntity selectedAction;
	private Long selectedTargetId;
	private List<Long> selectedTargetIds = new ArrayList<>();
	private List<ActionTargetEntity> items;
	private List<TargetEntity> targets;

	public ActionTargetBean(IActionTargetService service, IActionService actionService, ITargetService targetService)
	{
		this.service = service;
		this.actionService = actionService;
		this.targetService = targetService;
	}

	public List<Long> getSelectedTargetIds()
	{
		return selectedTargetIds;
	}

	public void setSelectedTargetIds(List<Long> selectedTargetIds)
	{
		this.selectedTargetIds = selectedTargetIds;
	}

	public void saveMultiple()
	{
		if (selectedTargetIds == null || selectedTargetIds.isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione pelo menos uma Meta."));
			return;
		}
		if (selected.getFinancialTarget() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a meta financeira."));
			return;
		}
		if (selected.getExpected_contribution() == null || selected.getExpected_contribution().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a contribuição esperada."));
			return;
		}
		for (Long targetId : selectedTargetIds)
		{
			ActionTargetEntity link = new ActionTargetEntity();
			link.setAction(selectedAction);
			link.setTarget(targetService.findById(targetId).orElse(null));
			link.setFinancialTarget(selected.getFinancialTarget());
			link.setExpected_contribution(selected.getExpected_contribution());
			service.save(link);
		}
		selected = new ActionTargetEntity();
		if (selectedAction != null)
		{
			selected.setAction(selectedAction);
		}
		selectedTargetIds = new ArrayList<>();
		selectedTargetId = null;
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Metas adicionadas com sucesso."));
	}

	public String goToConfirm()
	{
		if (actionId == null && selectedAction != null)
		{
			actionId = selectedAction.getId();
		}
		return "/pages/monitoring/action-target-confirm?faces-redirect=true&actionId=" + actionId;
	}

	public void load()
	{
		if (actionId != null)
		{
			selectedAction = actionService.findById(actionId).orElse(null);
			items = null;
			targets = null;
			resetForm();
		}
	}

	private void resetForm()
	{
		selected = new ActionTargetEntity();
		selectedTargetId = null;
		selectedTargetIds = new ArrayList<>();
		if (selectedAction != null)
		{
			selected.setAction(selectedAction);
		}
	}

	public List<ActionTargetEntity> getItems()
	{
		if (items == null)
		{
			if (actionId == null)
			{
				items = service.findAll();
			} else
			{
				items = service.findByActionId(actionId);
			}
		}
		return items;
	}

	public List<TargetEntity> getTargets()
	{
		if (targets == null)
		{
			targets = targetService.findAll();
		}
		return targets;
	}

	public String save()
	{
		if (selectedTargetId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a Meta."));
			return null;
		}
		if (selected.getExpected_contribution() == null || selected.getExpected_contribution().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a contribuição esperada."));
			return null;
		}
		if (selected.getFinancialTarget() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a meta financeira."));
			return null;
		}
		selected.setAction(selectedAction);
		selected.setTarget(targetService.findById(selectedTargetId).orElse(null));
		selected = service.save(selected);
		items = null;
		resetForm();
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Meta associada à acção."));
		return null;
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
	}

	public void prepareEdit(ActionTargetEntity item)
	{
		selected = item;
		selectedTargetId = item.getTarget() != null ? item.getTarget().getId() : null;
		selectedTargetIds = new ArrayList<>();
		if (selectedTargetId != null)
		{
			selectedTargetIds.add(selectedTargetId);
		}
	}

	public void prepareNew()
	{
		resetForm();
	}

	public ActionTargetEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ActionTargetEntity selected)
	{
		this.selected = selected;
	}

	public Long getActionId()
	{
		return actionId;
	}

	public void setActionId(Long actionId)
	{
		this.actionId = actionId;
	}

	public ActionEntity getSelectedAction()
	{
		return selectedAction;
	}

	public void setSelectedAction(ActionEntity selectedAction)
	{
		this.selectedAction = selectedAction;
	}

	public Long getSelectedTargetId()
	{
		return selectedTargetId;
	}

	public void setSelectedTargetId(Long selectedTargetId)
	{
		this.selectedTargetId = selectedTargetId;
	}
}