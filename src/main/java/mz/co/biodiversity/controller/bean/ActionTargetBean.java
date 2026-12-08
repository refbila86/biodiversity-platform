package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.ITargetService;
import mz.co.biodiversity.service.IUserAccountService;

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

	private List<ActionTargetEntity> items;
	private List<ActionTargetEntity> pendingItems = new ArrayList<>();

	private List<TargetEntity> targets;

	@Autowired
	private IUserAccountService userAccountService;

	public ActionTargetBean(IActionTargetService service, IActionService actionService, ITargetService targetService)
	{
		this.service = service;
		this.actionService = actionService;
		this.targetService = targetService;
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
		if (selectedAction != null)
		{
			selected.setAction(selectedAction);
		}
	}

	private void addMessage(FacesMessage.Severity severity, String summary, String detail)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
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
		List<ActionTargetEntity> all = new ArrayList<>(items);
		all.addAll(pendingItems);
		return all;
	}

	public List<ActionTargetEntity> getConfirmItems()
	{
		return getItems();
	}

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

	public List<TargetEntity> getTargets()
	{
		if (targets == null)
		{
			targets = targetService.findAll();
		}
		return targets;
	}

	// ADICIONAR — SÓ LISTA NA GRELHA, NÃO GRAVA + NÃO PERMITE DUPLICADO
	public void save()
	{
		if (selectedTargetId == null)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a Meta.");
			return;
		}
		if (selected.getExpected_contribution() == null || selected.getExpected_contribution().trim().isEmpty())
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a contribuição esperada.");
			return;
		}
		if (selected.getFinancialTarget() == null)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a meta financeira.");
			return;
		}

		// TRAVA: não permite 2 metas iguais na mesma acção
		for (ActionTargetEntity existing : getItems())
		{
			if (existing == null || existing.getTarget() == null || existing.getTarget().getId() == null)
			{
				continue;
			}
			if (!selectedTargetId.equals(existing.getTarget().getId()))
			{
				continue;
			}
			if (selected.getId() != null && selected.getId().equals(existing.getId()))
			{
				continue;
			}
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Esta meta já foi adicionada a esta acção. Selecione outra meta.");
			return;
		}

		// Se for edição de uma linha já gravada, só actualiza, não cria duplicado
		if (selected.getId() != null)
		{
			selected.setAction(selectedAction);
			selected.setTarget(targetService.findById(selectedTargetId).orElse(null));
			resetForm();
			addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Meta actualizada na grelha.");
			return;
		}

		ActionTargetEntity link = new ActionTargetEntity();
		link.setAction(selectedAction);
		link.setTarget(targetService.findById(selectedTargetId).orElse(null));
		link.setFinancialTarget(selected.getFinancialTarget());
		link.setExpected_contribution(selected.getExpected_contribution());
		pendingItems.add(link);
		resetForm();
		addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Meta adicionada à grelha. Ainda não foi gravada.");
	}

	public void delete(ActionTargetEntity item)
	{
		if (item == null)
		{
			return;
		}
		if (item.getId() == null)
		{
			// linha ainda não gravada: só sai da grelha
			pendingItems.remove(item);
		} else
		{
			deleteSaved(item.getId());
		}
	}

	public void delete(Long id)
	{
		if (id == null)
		{
			return;
		}
		deleteSaved(id);
	}

	// Elimina uma meta já gravada. Se existirem acções planificadas ligadas a ela
	// (action_planned.action_target_id), a base de dados recusa — mostramos uma
	// mensagem clara em vez de deixar rebentar a excepção.
	private void deleteSaved(Long id)
	{
		try
		{
			service.deleteById(id);
			items = null;
			addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Meta removida da acção.");
		} catch (DataIntegrityViolationException e)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Não foi possível eliminar",
					"Esta meta já tem valores planificados (acção planificada). Remova primeiro a planificação.");
		}
	}

	public void prepareEdit(ActionTargetEntity item)
	{
		if (item == null)
		{
			return;
		}
		if (item.getId() == null)
		{
			pendingItems.remove(item);
			selected = item;
		} else
		{
			selected = item;
		}
		selectedTargetId = item.getTarget() != null ? item.getTarget().getId() : null;
	}

	public void prepareNew()
	{
		resetForm();
	}

	public String goToConfirm()
	{
		if (actionId == null && selectedAction != null)
		{
			actionId = selectedAction.getId();
		}
		return "/pages/monitoring/action-target-confirm?faces-redirect=true&actionId=" + actionId;
	}

	public String backToTarget()
	{
		if (actionId == null && selectedAction != null)
		{
			actionId = selectedAction.getId();
		}
		return "/pages/monitoring/action-target?faces-redirect=true&actionId=" + actionId;
	}

	public String confirm()
	{
		for (ActionTargetEntity link : pendingItems)
		{
			service.save(link);
		}
		pendingItems.clear();
		items = null;

		// Ao gravar a meta, a acção passa automaticamente para EM CURSO
		if (selectedAction != null && selectedAction.getId() != null)
		{
			selectedAction.setEstado(ActionEstadoEnum.EM_CURSO);
			actionService.save(selectedAction);
		}

		addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Metas gravadas com sucesso.");
		return "/pages/monitoring/action?faces-redirect=true";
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

	public List<ActionTargetEntity> getPendingItems()
	{
		return pendingItems;
	}
}