package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.service.IActionBudgetService;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;

@Component
@Scope("session")
public class ActionBudgetBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private IActionBudgetService service;

	@Autowired
	private IActionService actionService;

	@Autowired
	private ActionTargetBean actionTargetBean;

	@Autowired
	private ActionPlannedBean actionPlannedBean;

	@Autowired
	private IActionBudgetService actionBudgetService;

	@Autowired
	private IActionPlannedService actionPlannedService;

	private List<ActionBudgetEntity> items;
	private ActionBudgetEntity selected;
	private Long selectedActionId;
	private long totalCount;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		if (selectedActionId != null)
		{
			items = service.findByActionId(selectedActionId);
		} else
		{
			items = service.findAll();
		}
		totalCount = items.size();
		if (selected == null)
		{
			selected = new ActionBudgetEntity();
		}
	}

	// Chamado pelo botão "Adicionar Acção Orçamental" na tela da Acção
	public String prepareForAction(Long actionId)
	{
		this.selectedActionId = actionId;
		this.selected = new ActionBudgetEntity();
		this.selected.setAction_id(actionId);

		// Carrega meta + planificada DESTA acção, para consulta no 1º ecrã
		ActionEntity action = actionService.findById(actionId).orElse(null);

		if (action != null)
		{
			// Inicializa o proxy do UGB aqui, dentro da transacção,
			// para a página não tentar ler um proxy já fechado
			if (action.getUgb() != null)
			{
				action.getUgb().getName();
				action.getUgb().getAcronym();
			}
			actionTargetBean.setActionId(actionId);
			actionTargetBean.load();
			actionPlannedBean.prepareNew(action);
		}
		load();
		return "/pages/monitoring/action-budget?faces-redirect=true";
	}

	public String goToForm()
	{
		if (selected == null)
		{
			selected = new ActionBudgetEntity();
			selected.setAction_id(selectedActionId);
		}
		return "/pages/monitoring/action-budget-data?faces-redirect=true";
	}

	public String goToConfirm()
	{
		if (selected.getAction_id() == null)
		{
			selected.setAction_id(selectedActionId);
		}
		return "/pages/monitoring/action-budget-data-confirm?faces-redirect=true";
	}

	public String backToForm()
	{
		return "/pages/monitoring/action-budget-data?faces-redirect=true";
	}

	public String backToBudget()
	{
		return "/pages/monitoring/action-budget?faces-redirect=true";
	}

	public String backToActions()
	{
		return "/pages/monitoring/action?faces-redirect=true";
	}

	public void prepareNew()
	{
		selected = new ActionBudgetEntity();
		selected.setAction_id(selectedActionId);
	}

	public void prepareEdit(ActionBudgetEntity entity)
	{
		selected = entity;
		selectedActionId = entity.getAction_id();
	}

	public String save()
	{
		if (selected.getAction_id() == null)
		{
			selected.setAction_id(selectedActionId);
		}
		service.save(selected);
		// Ao gravar o orçamento, a acção passa automaticamente para ORÇAMENTADA
		if (selectedActionId != null)
		{
			ActionEntity action = actionService.findById(selectedActionId).orElse(null);
			if (action != null)
			{
				action.setEstado(ActionEstadoEnum.ORÇAMENTADA);
				actionService.save(action);
			}
		}
		load();
		addMessage("Orçamento da acção gravado com sucesso.");
		return "/pages/monitoring/action?faces-redirect=true";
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

	public BigDecimal plannedTotalByAction(Long actionId)
	{
		if (actionId == null)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		{
			for (ActionPlannedEntity p : actionPlannedService.findByActionId(actionId))
				if (p != null && p.getPlannedValue() != null)
				{
					total = total.add(p.getPlannedValue());
				}
		}
		return total;
	}

	public BigDecimal budgetedTotalByAction(Long actionId)
	{
		if (actionId == null)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		for (ActionBudgetEntity b : actionBudgetService.findByActionId(actionId))
		{
			if (b != null && b.getRevised_amount() != null)
			{
				total = total.add(b.getRevised_amount());
			}
		}
		return total;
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

	public Long getSelectedActionId()
	{
		return selectedActionId;
	}

	public void setSelectedActionId(Long selectedActionId)
	{
		this.selectedActionId = selectedActionId;
	}

	public long getTotalCount()
	{
		return totalCount;
	}
}