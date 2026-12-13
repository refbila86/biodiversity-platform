package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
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
	private ActionEntity selectedAction;

	// Espelhos para a tela - o valor que grava vive no selected
	private boolean biodiversity;
	private BigDecimal biodiversityPercentage = BigDecimal.ZERO;
	private BigDecimal remainingApprovedValue = BigDecimal.ZERO;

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

	public String prepareForAction(Long actionId)
	{
		this.selectedActionId = actionId;
		this.selected = new ActionBudgetEntity();
		this.selected.setAction_id(actionId);
		// NOVO: inicializa os campos que vão ser gravados
		this.selected.setBiodiversity(Boolean.FALSE);
		this.selected.setRevised_amount(BigDecimal.ZERO);
		this.selected.setBiodiversity_percentage(BigDecimal.ZERO);
		this.selected.setRemaining_approved_amount(BigDecimal.ZERO);

		ActionEntity action = actionService.findById(actionId).orElse(null);

		if (action != null)
		{
			if (action.getUgb() != null)
			{
				action.getUgb().getName();
				action.getUgb().getAcronym();
			}
			actionTargetBean.setActionId(actionId);
			actionTargetBean.load();
			actionPlannedBean.prepareNew(action);
		}
		this.selectedAction = action;

		this.biodiversity = false;
		this.biodiversityPercentage = BigDecimal.ZERO;
		this.remainingApprovedValue = BigDecimal.ZERO;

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
		syncBiodiversityToSelected();
		recalculateBiodiversity();
		return "/pages/monitoring/action-budget-data?faces-redirect=true";
	}

	public String goToConfirm()
	{
		if (selected.getAction_id() == null)
		{
			selected.setAction_id(selectedActionId);
		}
		if (!biodiversity && selected != null)
		{
			selected.setRevised_amount(BigDecimal.ZERO);
		}
		syncBiodiversityToSelected();
		recalculateBiodiversity();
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
		selected.setBiodiversity(Boolean.FALSE);
		selected.setRevised_amount(BigDecimal.ZERO);
		selected.setBiodiversity_percentage(BigDecimal.ZERO);
		selected.setRemaining_approved_amount(BigDecimal.ZERO);
		this.biodiversity = false;
		this.biodiversityPercentage = BigDecimal.ZERO;
		this.remainingApprovedValue = BigDecimal.ZERO;
	}

	public void prepareEdit(ActionBudgetEntity entity)
	{
		selected = entity;
		selectedActionId = entity.getAction_id();
		if (selectedActionId != null)
		{
			this.selectedAction = actionService.findById(selectedActionId).orElse(null);
			if (this.selectedAction != null && this.selectedAction.getUgb() != null)
			{
				this.selectedAction.getUgb().getName();
				this.selectedAction.getUgb().getAcronym();
			}
		}
		// CORRIGIDO: lê a flag gravada, não deduz pelo revisto
		this.biodiversity = selected.getBiodiversity() != null && selected.getBiodiversity();
		this.biodiversityPercentage = selected.getBiodiversity_percentage() != null ? selected.getBiodiversity_percentage() : BigDecimal.ZERO;
		this.remainingApprovedValue = selected.getRemaining_approved_amount() != null ? selected.getRemaining_approved_amount() : BigDecimal.ZERO;
		recalculateBiodiversity();
	}

	// ---- FLAG BIODIVERSIDADE ----

	public void onBiodiversityChange()
	{
		if (selected == null)
		{
			return;
		}
		if (!biodiversity)
		{
			selected.setRevised_amount(BigDecimal.ZERO);
			this.biodiversityPercentage = BigDecimal.ZERO;
			this.remainingApprovedValue = selected.getApproved_amount() != null ? selected.getApproved_amount() : BigDecimal.ZERO;
		} else
		{
			recalculateBiodiversity();
		}
		syncBiodiversityToSelected();
	}

	public void onRevisedChange()
	{
		if (!biodiversity)
		{
			if (selected != null)
			{
				selected.setRevised_amount(BigDecimal.ZERO);
				this.remainingApprovedValue = selected.getApproved_amount() != null ? selected.getApproved_amount() : BigDecimal.ZERO;
			}
			this.biodiversityPercentage = BigDecimal.ZERO;
			syncBiodiversityToSelected();
			return;
		}
		recalculateBiodiversity();
	}

	public void onApprovedChange()
	{
		recalculateBiodiversity();
	}

	private void recalculateBiodiversity()
	{
		if (selected == null)
		{
			this.biodiversityPercentage = BigDecimal.ZERO;
			this.remainingApprovedValue = BigDecimal.ZERO;
			return;
		}
		BigDecimal approved = selected.getApproved_amount() != null ? selected.getApproved_amount() : BigDecimal.ZERO;
		BigDecimal revised = selected.getRevised_amount() != null ? selected.getRevised_amount() : BigDecimal.ZERO;

		if (BigDecimal.ZERO.compareTo(revised) > 0)
		{
			revised = BigDecimal.ZERO;
			selected.setRevised_amount(revised);
		}

		if (!biodiversity || BigDecimal.ZERO.compareTo(approved) == 0)
		{
			this.biodiversityPercentage = BigDecimal.ZERO;
		} else
		{
			// % = (Revisto / Aprovado) * 100
			this.biodiversityPercentage = revised.multiply(new BigDecimal("100")).divide(approved, 2, RoundingMode.HALF_UP);
		}

		if (biodiversity)
		{
			this.remainingApprovedValue = approved.subtract(revised);
		} else
		{
			this.remainingApprovedValue = approved;
		}
		// CORRIGIDO: escreve o cálculo no selected, senão o save() não grava
		syncBiodiversityToSelected();
	}

	// Escreve os 3 campos calculados no selected, para o save() gravar
	private void syncBiodiversityToSelected()
	{
		if (selected == null)
		{
			return;
		}
		selected.setBiodiversity(Boolean.valueOf(biodiversity));
		selected.setBiodiversity_percentage(biodiversityPercentage);
		selected.setRemaining_approved_amount(remainingApprovedValue);
	}

	public String save()
	{
		if (selected.getAction_id() == null)
		{
			selected.setAction_id(selectedActionId);
		}
		if (!biodiversity)
		{
			selected.setRevised_amount(BigDecimal.ZERO);
		}
		// CORRIGIDO: garante que está tudo no selected antes de gravar
		recalculateBiodiversity();
		syncBiodiversityToSelected();
		service.save(selected);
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
		for (ActionPlannedEntity p : actionPlannedService.findByActionId(actionId))
		{
			if (p != null && p.getPlannedValue() != null)
			{
				total = total.add(p.getPlannedValue());
			}
		}
		return total;
	}

	public void onFiscalYearChange()
	{
		if (selected == null)
		{
			return;
		}
		if (selected.getFiscal_year() == null)
		{
			selected.setYear(null);
			return;
		}
		// FiscalYearEntity já tem o campo year (ex.: 2026)
		selected.setYear(selected.getFiscal_year().getYear());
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

	// ---- Getters / Setters ----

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

	public ActionEntity getSelectedAction()
	{
		return selectedAction;
	}

	public void setSelectedAction(ActionEntity selectedAction)
	{
		this.selectedAction = selectedAction;
	}

	public List<?> getRows()
	{
		if (actionPlannedBean == null)
		{
			return Collections.emptyList();
		}
		return actionPlannedBean.getRows();
	}

	public BigDecimal getTotalFinancialTarget()
	{
		if (actionPlannedBean == null)
		{
			return BigDecimal.ZERO;
		}
		return actionPlannedBean.getTotalFinancialTarget();
	}

	public BigDecimal getTotalPlannedValue()
	{
		if (actionPlannedBean == null)
		{
			return BigDecimal.ZERO;
		}
		return actionPlannedBean.getTotalPlannedValue();
	}

	public boolean isBiodiversity()
	{
		return biodiversity;
	}

	public void setBiodiversity(boolean biodiversity)
	{
		this.biodiversity = biodiversity;
	}

	public boolean getBiodiversity()
	{
		return biodiversity;
	}

	public BigDecimal getBiodiversityPercentage()
	{
		return biodiversityPercentage;
	}

	public void setBiodiversityPercentage(BigDecimal biodiversityPercentage)
	{
		this.biodiversityPercentage = biodiversityPercentage;
	}

	public BigDecimal getRemainingApprovedValue()
	{
		return remainingApprovedValue;
	}

	public void setRemainingApprovedValue(BigDecimal remainingApprovedValue)
	{
		this.remainingApprovedValue = remainingApprovedValue;
	}
}