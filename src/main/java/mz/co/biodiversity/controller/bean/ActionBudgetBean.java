package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.service.IActionBudgetService;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.IStrategicInstrumentService;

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

	@Autowired
	private IActionTargetService actionTargetService;

	@Autowired
	private IStrategicInstrumentService strategicInstrumentService;

	private List<ActionBudgetEntity> items;
	private ActionBudgetEntity selected;
	private Long selectedActionId;
	private long totalCount;
	private ActionEntity selectedAction;
	private Long planningInstrumentId;

	// Instrumentos das metas da UGB — para a combo de action-budget-data
	private List<StrategicInstrumentEntity> instrumentsForUgbTargets = new ArrayList<>();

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
		this.selected.setBiodiversity(Boolean.FALSE);
		this.selected.setBiodiversity_amount(biodiversityPercentage);
		this.selected.setBiodiversity_percentage(BigDecimal.ZERO);
		this.selected.setRemaining_approved_amount(BigDecimal.ZERO);

		// CORRIGIDO: novo orçamento começa sem instrumento
		this.planningInstrumentId = null;
		this.selected.setPlanning_instrument(null);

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

		// Carrega os instrumentos das metas da UGB desta acção
		loadInstrumentsForUgbTargets();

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
		// Garante que a lista está carregada mesmo que se entre directo no form
		if (instrumentsForUgbTargets == null || instrumentsForUgbTargets.isEmpty())
			loadInstrumentsForUgbTargets();
		// Se já houver instrumento no selected (a voltar do confirmar), mostra-o na combo
		if (planningInstrumentId == null && selected.getPlanning_instrument() != null)
			planningInstrumentId = selected.getPlanning_instrument().getId();
		syncBiodiversityToSelected();
		recalculateBiodiversity();
		return "/pages/monitoring/action-budget-data?faces-redirect=true";
	}

	public String goToConfirm()
	{
		if (selected == null)
			return null;
		if (selected.getAction_id() == null)
		{
			selected.setAction_id(selectedActionId);
		}
		// CORRIGIDO: resolve o id da combo para a entidade — sem converter
		resolvePlanningInstrument();
		if (selected.getPlanning_instrument() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "O instrumento é obrigatório.", null));
			return null;
		}
		if (!biodiversity)
		{
			selected.setBiodiversity_amount(BigDecimal.ZERO);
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
		selected.setBiodiversity_amount(BigDecimal.ZERO);
		selected.setBiodiversity_percentage(BigDecimal.ZERO);
		selected.setRemaining_approved_amount(BigDecimal.ZERO);
		// CORRIGIDO: limpa o instrumento
		this.planningInstrumentId = null;
		selected.setPlanning_instrument(null);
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
		// CORRIGIDO: ao editar, carrega o id do instrumento que já estava gravado
		this.planningInstrumentId = (selected.getPlanning_instrument() != null)
				? selected.getPlanning_instrument().getId()
				: null;
		this.biodiversity = selected.getBiodiversity() != null && selected.getBiodiversity();
		this.biodiversityPercentage = selected.getBiodiversity_percentage() != null ? selected.getBiodiversity_percentage() : BigDecimal.ZERO;
		this.remainingApprovedValue = selected.getRemaining_approved_amount() != null ? selected.getRemaining_approved_amount() : BigDecimal.ZERO;
		// Ao editar, também traz os instrumentos da UGB
		loadInstrumentsForUgbTargets();
		recalculateBiodiversity();
	}

	// ===== INSTRUMENTOS ASSOCIADOS ÀS METAS DA UGB =====

	/**
	 * UGB da acção seleccionada -> todas as acções dessa UGB -> ActionTarget de
	 * cada acção (as metas) -> Target.strategic_instrument_id -> instrumentos
	 * distintos, ordenados por acrónimo.
	 *
	 * Se a UGB não tiver metas, a lista fica vazia e a tela mostra o aviso.
	 */
	public void loadInstrumentsForUgbTargets()
	{
		instrumentsForUgbTargets = new ArrayList<>();
		try
		{
			if (selectedAction == null || selectedAction.getUgb() == null || selectedAction.getUgb().getId() == null)
				return;

			Long ugbId = selectedAction.getUgb().getId();

			// 1. Todas as acções da UGB
			List<ActionEntity> allActions = actionService.findAll();
			if (allActions == null || allActions.isEmpty())
				return;

			List<Long> ugbActionIds = allActions.stream().filter(a -> a != null && a.getUgb() != null && ugbId.equals(a.getUgb().getId()))
					.map(ActionEntity::getId).filter(id -> id != null).collect(Collectors.toList());
			if (ugbActionIds.isEmpty())
				return;

			// 2. Metas (ActionTarget) dessas acções -> ids dos instrumentos
			Set<Long> instrumentIds = new LinkedHashSet<>();
			for (Long actionId : ugbActionIds)
			{
				List<ActionTargetEntity> targets = actionTargetService.findByActionId(actionId);
				if (targets == null)
					continue;
				for (ActionTargetEntity at : targets)
				{
					if (at == null || at.getTarget() == null)
						continue;
					// CORRIGIDO: a meta pode não ter instrumento — sem isto dava NullPointer e lista vazia
					if (at.getTarget().getStrategic_instrument_id() == null)
						continue;
					Long instrumentId = at.getTarget().getStrategic_instrument_id().getId();
					if (instrumentId != null)
						instrumentIds.add(instrumentId);
				}
			}
			if (instrumentIds.isEmpty())
				return;

			// 3. Carrega os instrumentos distintos
			for (Long instrumentId : instrumentIds)
			{
				StrategicInstrumentEntity si = strategicInstrumentService.findById(instrumentId).orElse(null);
				if (si != null)
					instrumentsForUgbTargets.add(si);
			}
			instrumentsForUgbTargets.sort((a, b) ->
			{
				String acA = a.getAcronym() == null ? "" : a.getAcronym();
				String acB = b.getAcronym() == null ? "" : b.getAcronym();
				return acA.compareToIgnoreCase(acB);
			});
		} catch (Exception e)
		{
			instrumentsForUgbTargets = new ArrayList<>();
		}
	}

	/**
	 * Converte o id escolhido na combo (sem converter JSF) para a entidade
	 * e mete em selected.planning_instrument. Chamada no Próximo e no Gravar.
	 */
	private void resolvePlanningInstrument()
	{
		if (selected == null)
			return;
		if (planningInstrumentId == null)
		{
			selected.setPlanning_instrument(null);
			return;
		}
		// Se já está resolvido e é o mesmo id, não vai à base outra vez
		if (selected.getPlanning_instrument() != null
				&& planningInstrumentId.equals(selected.getPlanning_instrument().getId()))
			return;
		selected.setPlanning_instrument(strategicInstrumentService.findById(planningInstrumentId).orElse(null));
	}

	// ID do instrumento escolhido na combo — sem converter, sem equals()

	public Long getPlanningInstrumentId()
	{
		return planningInstrumentId;
	}

	public void setPlanningInstrumentId(Long planningInstrumentId)
	{
		this.planningInstrumentId = planningInstrumentId;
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
			selected.setBiodiversity_amount(BigDecimal.ZERO);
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
				selected.setBiodiversity_amount(BigDecimal.ZERO);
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
		BigDecimal revised = selected.getBiodiversity_amount() != null ? selected.getBiodiversity_amount() : BigDecimal.ZERO;

		if (BigDecimal.ZERO.compareTo(revised) > 0)
		{
			revised = BigDecimal.ZERO;
			selected.setBiodiversity_amount(revised);
		}

		if (!biodiversity || BigDecimal.ZERO.compareTo(approved) == 0)
		{
			this.biodiversityPercentage = BigDecimal.ZERO;
		} else
		{
			this.biodiversityPercentage = revised.multiply(new BigDecimal("100")).divide(approved, 2, RoundingMode.HALF_UP);
		}

		if (biodiversity)
		{
			this.remainingApprovedValue = approved.subtract(revised);
		} else
		{
			this.remainingApprovedValue = approved;
		}
		syncBiodiversityToSelected();
	}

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
		if (selected == null)
			return null;
		if (selected.getAction_id() == null)
		{
			selected.setAction_id(selectedActionId);
		}
		// CORRIGIDO: garante que o instrumento da combo vai gravado mesmo que se grave directo
		resolvePlanningInstrument();
		if (!biodiversity)
		{
			selected.setBiodiversity_amount(BigDecimal.ZERO);
		}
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
			if (b != null && b.getBiodiversity_amount() != null)
			{
				total = total.add(b.getBiodiversity_amount());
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
		loadInstrumentsForUgbTargets();
	}

	public List<StrategicInstrumentEntity> getInstrumentsForUgbTargets()
	{
		return instrumentsForUgbTargets;
	}

	public void setInstrumentsForUgbTargets(List<StrategicInstrumentEntity> instrumentsForUgbTargets)
	{
		this.instrumentsForUgbTargets = instrumentsForUgbTargets;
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