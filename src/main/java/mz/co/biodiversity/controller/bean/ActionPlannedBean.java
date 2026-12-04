package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionTargetService;

@Component("actionPlannedBean")
@SessionScope
public class ActionPlannedBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private transient IActionPlannedService actionPlannedService;
	@Autowired
	private transient IActionTargetService actionTargetService;

	private ActionEntity selectedAction;
	private List<PlannedRow> rows = new ArrayList<>();
	private List<ActionPlannedEntity> items = new ArrayList<>();

	public String prepareNew(ActionEntity action)
	{
		this.selectedAction = action;
		rows = new ArrayList<>();

		// 1. Vai buscar SÓ as metas desta acção no Action-Target
		List<ActionTargetEntity> links = actionTargetService.findByActionId(action.getId());
		if (links != null)
		{
			for (ActionTargetEntity link : links)
			{
				// 2. Se já tem valor planificado, traz o valor existente
				BigDecimal existing = actionPlannedService.findByActionAndTarget(action.getId(), link.getTarget().getId())
						.map(ActionPlannedEntity::getPlannedValue).orElse(null);
				rows.add(new PlannedRow(link, existing));
			}
		}
		return "/pages/monitoring/action-planned?faces-redirect=true";
	}

	public String goToConfirm()
	{
		List<PlannedRow> filled = new ArrayList<>();
		for (PlannedRow r : rows)
		{
			if (r.getPlannedValue() != null)
			{
				filled.add(r);
			}
		}
		if (filled.isEmpty())
		{
			return null;
		}
		rows = filled;
		return "/pages/monitoring/action-planned-confirm?faces-redirect=true";
	}

	public String confirm()
	{
		for (PlannedRow r : rows)
		{
			// Evita duplicar: se já existe, actualiza; se não, cria
			ActionPlannedEntity e = actionPlannedService.findByActionAndTarget(selectedAction.getId(), r.getActionTarget().getTarget().getId())
					.orElse(new ActionPlannedEntity());
			e.setAction(selectedAction);
			e.setActionTarget(r.getActionTarget());
			e.setTarget(r.getActionTarget().getTarget());
			e.setPlannedValue(r.getPlannedValue());
			if (e.getId() == null)
			{
				e.setCreatedAt(LocalDateTime.now());
			}
			actionPlannedService.save(e);
		}
		rows = new ArrayList<>();
		loadItems();
		return "/pages/monitoring/action?faces-redirect=true";
	}

	public String cancel()
	{
		rows = new ArrayList<>();
		return "/pages/monitoring/action?faces-redirect=true";
	}

	public void loadItems()
	{
		items = actionPlannedService.findAll();
		if (items == null)
		{
			items = new ArrayList<>();
		}
	}

	public ActionEntity getSelectedAction()
	{
		return selectedAction;
	}

	public List<PlannedRow> getRows()
	{
		return rows;
	}

	public List<ActionPlannedEntity> getItems()
	{
		return items;
	}

	public static class PlannedRow implements Serializable
	{
		private ActionTargetEntity actionTarget;
		private BigDecimal plannedValue;

		public PlannedRow(ActionTargetEntity actionTarget, BigDecimal plannedValue)
		{
			this.actionTarget = actionTarget;
			this.plannedValue = plannedValue;
		}

		public ActionTargetEntity getActionTarget()
		{
			return actionTarget;
		}

		public void setActionTarget(ActionTargetEntity actionTarget)
		{
			this.actionTarget = actionTarget;
		}

		public BigDecimal getPlannedValue()
		{
			return plannedValue;
		}

		public void setPlannedValue(BigDecimal plannedValue)
		{
			this.plannedValue = plannedValue;
		}
	}
}