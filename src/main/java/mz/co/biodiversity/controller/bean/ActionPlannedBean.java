package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("actionPlannedBean")
@SessionScope
public class ActionPlannedBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private transient IActionPlannedService actionPlannedService;
	@Autowired
	private transient IActionTargetService actionTargetService;

	@Autowired
	private IUserAccountService userAccountService;

	private ActionEntity selectedAction;

	// Metas (ActionTarget) já associadas a esta acção
	private List<ActionTargetEntity> availableTargets = new ArrayList<>();

	private int currentYear = java.time.LocalDate.now().getYear();

	// Grelha: UMA linha por meta associada à acção. O utilizador só digita o valor.
	private List<PlannedRow> rows = new ArrayList<>();

	@Autowired
	private transient IActionService actionService;

	private Long getCurrentUserId()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
			return null;

		String login = auth.getName();
		UserAccountEntity user = userAccountService.findByEmail(login).orElse(null);
		if (user == null)
			user = userAccountService.findByUsername(login).orElse(null);
		return user != null ? user.getId() : null;
	}

	// Chamado por ActionBean.prepareNewActionPlanned(): traz as associações já
	// feitas
	public String prepareNew(ActionEntity action)
	{
		this.selectedAction = action;
		this.rows = new ArrayList<>();
		this.availableTargets = new ArrayList<>();

		if (action != null && action.getId() != null)
		{
			// 1) Metas associadas à acção (action_target)
			List<ActionTargetEntity> links = actionTargetService.findByAction(action.getId());
			if (links == null || links.isEmpty())
			{
				// Fallback se o findByAction ainda não existir
				List<ActionTargetEntity> all = actionTargetService.findAll();
				if (all != null)
				{
					for (ActionTargetEntity l : all)
					{
						if (l.getAction() != null && action.getId().equals(l.getAction().getId()))
						{
							availableTargets.add(l);
						}
					}
				}
			} else
			{
				availableTargets.addAll(links);
			}

			// 2) Valores já planificados neste ano (action_planned), por meta
			Map<Long, ActionPlannedEntity> savedByTarget = new HashMap<>();
			List<ActionPlannedEntity> saved = actionPlannedService.findByAction(action.getId());
			if (saved != null)
			{
				for (ActionPlannedEntity p : saved)
				{
					if (p.getActionTarget() != null && p.getActionTarget().getId() != null && Boolean.TRUE.equals(p.getActive()) && p.getYear() != null
							&& p.getYear() == currentYear)
					{
						savedByTarget.putIfAbsent(p.getActionTarget().getId(), p);
					}
				}
			}

			// 3) Uma linha por meta; se já houver valor gravado, vem preenchido
			for (ActionTargetEntity t : availableTargets)
			{
				ActionPlannedEntity existing = savedByTarget.get(t.getId());
				rows.add(new PlannedRow(t, existing != null ? existing.getPlannedValue() : null, existing));
			}
		}
		return "/pages/monitoring/action-planned?faces-redirect=true";
	}

	// Total das metas financeiras de todas as linhas da grelha
	public BigDecimal getTotalFinancialTarget()
	{
		BigDecimal total = BigDecimal.ZERO;
		for (PlannedRow r : rows)
		{
			if (r.getActionTarget() != null && r.getActionTarget().getFinancialTarget() != null)
			{
				total = total.add(r.getActionTarget().getFinancialTarget());
			}
		}
		return total;
	}

	public BigDecimal getTotalPlannedValue()
	{
		BigDecimal total = BigDecimal.ZERO;
		for (PlannedRow r : rows)
		{
			if (r.getPlannedValue() != null)
			{
				total = total.add(r.getPlannedValue());
			}
		}
		return total;
	}

	// Só as linhas com valor digitado (usado no ecrã de confirmação)
	public List<PlannedRow> getFilledRows()
	{
		List<PlannedRow> filled = new ArrayList<>();
		for (PlannedRow r : rows)
		{
			if (r.getPlannedValue() != null)
			{
				filled.add(r);
			}
		}
		return filled;
	}

	public BigDecimal getFilledTotalFinancialTarget()
	{
		BigDecimal total = BigDecimal.ZERO;
		for (PlannedRow r : getFilledRows())
		{
			if (r.getActionTarget() != null && r.getActionTarget().getFinancialTarget() != null)
			{
				total = total.add(r.getActionTarget().getFinancialTarget());
			}
		}
		return total;
	}

	public String goToConfirm()
	{
		if (rows.isEmpty())
		{
			addMessage("Esta acção ainda não tem metas associadas. Adiciona primeiro as metas (Adicionar Acção Meta).");
			return null;
		}
		List<PlannedRow> filled = getFilledRows();
		if (filled.isEmpty())
		{
			addMessage("Digita o valor planificado de pelo menos uma meta antes de continuar.");
			return null;
		}
		for (PlannedRow r : filled)
		{
			if (r.getPlannedValue().signum() < 0)
			{
				addMessage("O valor planificado não pode ser negativo.");
				return null;
			}
		}
		return "/pages/monitoring/action-planned-confirm?faces-redirect=true";
	}

	public String confirm()
	{
		List<PlannedRow> filled = getFilledRows();
		if (filled.isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Digita o valor planificado de pelo menos uma meta antes de gravar."));
			return null;
		}

		Long userId = getCurrentUserId();

		for (PlannedRow r : filled)
		{
			ActionPlannedEntity entity = r.getExisting();
			boolean isNew = entity == null;

			if (isNew)
			{
				entity = new ActionPlannedEntity();
				entity.setAction(selectedAction);
				entity.setActionTarget(r.getActionTarget());
				entity.setYear(currentYear);
				entity.setCreated_by_id(userId);
				entity.setStatus("ACTIVE");
				entity.setActive(true);
			}

			entity.setPlannedValue(r.getPlannedValue());
			entity.setUpdated_by_id(userId);

			entity.applyAudit(userId, isNew);

			actionPlannedService.save(entity);
		}

		// Ao gravar a planificada, a acção passa automaticamente para PLANIFICADA
		if (selectedAction != null && selectedAction.getId() != null)
		{
			selectedAction.setEstado(ActionEstadoEnum.PLANIFICADA);
			selectedAction.setUpdated_by_id(userId);
			selectedAction.applyAudit(userId, false);
			actionService.save(selectedAction);
		}

		rows = new ArrayList<>();
		availableTargets = new ArrayList<>();

		return "/pages/monitoring/action?faces-redirect=true";
	}

	public String cancel()
	{
		rows = new ArrayList<>();
		return "/pages/monitoring/action?faces-redirect=true";
	}

	private void addMessage(String msg)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, msg, null));
	}

	public ActionEntity getSelectedAction()
	{
		return selectedAction;
	}

	public List<ActionTargetEntity> getAvailableTargets()
	{
		return availableTargets;
	}

	public List<PlannedRow> getRows()
	{
		return rows;
	}

	public static class PlannedRow implements Serializable
	{
		private static final long serialVersionUID = 1L;

		private ActionTargetEntity actionTarget;
		private BigDecimal plannedValue;
		// Registo já gravado em action_planned (null se ainda não existe)
		private ActionPlannedEntity existing;

		public PlannedRow(ActionTargetEntity actionTarget, BigDecimal plannedValue, ActionPlannedEntity existing)
		{
			this.actionTarget = actionTarget;
			this.plannedValue = plannedValue;
			this.existing = existing;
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

		public ActionPlannedEntity getExisting()
		{
			return existing;
		}

		public void setExisting(ActionPlannedEntity existing)
		{
			this.existing = existing;
		}
	}
}