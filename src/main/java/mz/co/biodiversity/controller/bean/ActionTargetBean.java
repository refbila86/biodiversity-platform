package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

	private ActionTargetEntity editingItem;
	private boolean editing;
	private boolean staged;
	private Long loadedActionId;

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
		// Nunca apagar o formulário num postback: os cliques (lápis,
		// Adicionar, Próximo) não podem limpar o que está a ser editado.
		// Isto vale mesmo que o onPostback="false" da página seja ignorado.
		FacesContext context = FacesContext.getCurrentInstance();
		if (context != null && context.isPostback())
		{
			return;
		}
		if (actionId != null)
		{
			// Voltar da confirmação com pendentes por gravar: NÃO recarregar
			// tudo da base de dados, senão a edição perde-se e a linha editada
			// volta a aparecer duplicada. Só refresca a acção e limpa o form.
			if (actionId.equals(loadedActionId) && !pendingItems.isEmpty())
			{
				selectedAction = actionService.findById(actionId).orElse(null);
				editingItem = null;
				editing = false;
				resetForm();
				return;
			}
			// Outra acção (ou primeira entrada): limpar os pendentes da acção
			// anterior para não os arrastar para esta.
			selectedAction = actionService.findById(actionId).orElse(null);
			items = null;
			targets = null;
			pendingItems.clear();
			editingItem = null;
			editing = false;
			loadedActionId = actionId;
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
		// CORRECÇÃO: uma linha editada já gravada está nos items E nos
		// pendingItems — sem este filtro aparecia DUAS VEZES na grelha.
		for (ActionTargetEntity pending : pendingItems)
		{
			if (pending == null)
			{
				continue;
			}
			boolean already = false;
			for (ActionTargetEntity existing : all)
			{
				if (existing == pending)
				{
					already = true;
					break;
				}
				if (pending.getId() != null && pending.getId().equals(existing.getId()))
				{
					already = true;
					break;
				}
			}
			if (!already)
			{
				all.add(pending);
			}
		}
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

	// Metas que o combo pode mostrar: todas menos as dos instrumentos
	// estratégicos já usados nesta acção. A linha em edição é excepção —
	// as metas do seu próprio instrumento continuam a aparecer, senão
	// ao editar o combo perdia a meta actual.
	public List<TargetEntity> getAvailableTargets()
	{
		if (getTargets() == null)
		{
			return new ArrayList<>();
		}
		Set<Long> usedInstrumentIds = new HashSet<>();
		for (ActionTargetEntity item : getItems())
		{
			if (item == null || item.getTarget() == null)
			{
				continue;
			}
			Long instrumentId = instrumentIdOfTarget(item.getTarget());
			if (instrumentId != null)
			{
				usedInstrumentIds.add(instrumentId);
			}
		}
		Long editingInstrumentId = editingItem != null ? instrumentIdOfTarget(editingItem.getTarget()) : null;
		List<TargetEntity> result = new ArrayList<>();
		for (TargetEntity t : targets)
		{
			if (t == null)
			{
				continue;
			}
			Long instrumentId = instrumentIdOfTarget(t);
			if (instrumentId != null && usedInstrumentIds.contains(instrumentId)
					&& !instrumentId.equals(editingInstrumentId))
			{
				continue; // instrumento já usado noutra linha — não mostrar
			}
			result.add(t);
		}
		return result;
	}

	public void save()
	{
		saveInternal();
	}

	// Grava a edição ou a meta nova. Devolve false se houver erro,
	// para o goToConfirm ficar na página e mostrar o erro.
	private boolean saveInternal()
	{
		if (selectedTargetId == null)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a Meta.");
			return false;
		}
		if (selected.getExpected_contribution() == null || selected.getExpected_contribution().trim().isEmpty())
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a contribuição esperada.");
			return false;
		}
		if (selected.getFinancialTarget() == null)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a meta financeira.");
			return false;
		}
		TargetEntity target = targetService.findById(selectedTargetId).orElse(null);
		if (target == null)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a Meta.");
			return editing;
		}
		Long newInstrumentId = instrumentIdOfTarget(target);

		// 1) ESTÁ A EDITAR — o editingItem é a própria linha, NÃO é duplicado.
		// Só bloqueia se a meta nova for de um instrumento que OUTRA linha já tem.
		if (editingItem != null)
		{
			if (duplicateFound(newInstrumentId, selectedTargetId, editingItem))
			{
				addMessage(FacesMessage.SEVERITY_ERROR, "Erro",
						"Este instrumento já foi adicionado a esta acção. Selecione uma meta de outro instrumento.");
				return false;
			}
			editingItem.setAction(selectedAction);
			editingItem.setTarget(target);
			editingItem.setFinancialTarget(selected.getFinancialTarget());
			editingItem.setExpected_contribution(selected.getExpected_contribution());
			if (editingItem.getId() != null && pendingItems != null && !pendingItems.contains(editingItem))
			{
				pendingItems.add(editingItem);
			}
			editingItem = null;
			resetForm();
			addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Meta actualizada na grelha.");
			return true;
		}

		// 2) É NOVA — bloqueia se o instrumento já estiver na grelha,
		// mesmo que a meta seja diferente da que já lá está.
		if (duplicateFound(newInstrumentId, selectedTargetId, null))
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Este instrumento já foi adicionado a esta acção. Selecione uma meta de outro instrumento.");
			return false;
		}
		ActionTargetEntity link = new ActionTargetEntity();
		link.setAction(selectedAction);
		link.setTarget(target);
		link.setFinancialTarget(selected.getFinancialTarget());
		link.setExpected_contribution(selected.getExpected_contribution());
		pendingItems.add(link);
		resetForm();
		addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Meta adicionada à grelha. Ainda não foi gravada.");
		return true;
	}

	// Há duplicado? Testa pelo INSTRUMENTO (uma meta por instrumento).
	// Se a meta não tiver instrumento, volta ao teste pela própria meta.
	private boolean duplicateFound(Long newInstrumentId, Long newTargetId, ActionTargetEntity skipItem)
	{
		if (newInstrumentId != null)
		{
			for (ActionTargetEntity existing : getItems())
			{
				if (existing == null || existing == skipItem || existing.getTarget() == null)
				{
					continue;
				}
				if (newInstrumentId.equals(instrumentIdOfTarget(existing.getTarget())))
				{
					return true;
				}
			}
			return false;
		}
		for (ActionTargetEntity existing : getItems())
		{
			if (existing == null || existing == skipItem || existing.getTarget() == null
					|| existing.getTarget().getId() == null)
			{
				continue;
			}
			if (newTargetId.equals(existing.getTarget().getId()))
			{
				return true;
			}
		}
		return false;
	}

	// Id do instrumento estratégico a que a meta pertence.
	private Long instrumentIdOfTarget(TargetEntity t)
	{
		if (t == null || t.getStrategic_instrument_id() == null)
		{
			return null;
		}
		return t.getStrategic_instrument_id().getId();
	}

	public void delete(ActionTargetEntity item)
	{
		if (item == null)
		{
			return;
		}
		// CORRECÇÃO: tirar sempre dos pendentes — senão uma linha editada
		// e eliminada voltava a ser gravada no Confirmar.
		pendingItems.remove(item);
		if (item.getId() == null)
		{
			return;
		}
		deleteSaved(item.getId());
	}

	public void delete(Long id)
	{
		if (id == null)
		{
			return;
		}
		deleteSaved(id);
	}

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

	public void cancelEdit()
	{
		editing = false;
		editingItem = null;
		selected = new ActionTargetEntity();
		selectedTargetId = null;
	}

	public void prepareEdits(ActionTargetEntity item)
	{
	}

	public void prepareNew()
	{
		resetForm();
	}

	public String goToConfirm()
	{
		// Se há uma edição em curso ou uma meta nova a meio de preencher,
		// grava primeiro para o valor alterado não se perder ao avançar.
		// Se a gravação falhar (ex.: instrumento duplicado), fica na página.
		if (editingItem != null || selectedTargetId != null)
		{
			if (!saveInternal())
			{
				return null;
			}
		}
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

	public void prepareEdit(ActionTargetEntity item)
	{
		if (item == null)
		{
			return;
		}
		editingItem = item;
		editing = true;
		selected = new ActionTargetEntity();
		selected.setId(item.getId());
		selected.setTarget(item.getTarget());
		selected.setFinancialTarget(item.getFinancialTarget());
		selected.setExpected_contribution(item.getExpected_contribution());
		selectedTargetId = item.getTarget() != null ? item.getTarget().getId() : null;
	}

	public String confirm()
	{
		Long userId = getCurrentUserId();
		for (ActionTargetEntity link : pendingItems)
		{
			if (link.getAction() == null)
			{
				link.setAction(selectedAction);
			}
			service.save(link);
		}
		pendingItems.clear();
		items = null;
		Long idDaAccao = null;
		if (selectedAction != null && selectedAction.getId() != null)
		{
			idDaAccao = selectedAction.getId();
		} else if (actionId != null)
		{
			idDaAccao = actionId;
		}
		if (idDaAccao != null)
		{
			ActionEntity action = actionService.findById(idDaAccao).orElse(null);
			if (action != null)
			{
				action.setEstado(ActionEstadoEnum.EM_CURSO);
				action.setUpdated_by_id(userId);
				action.applyAudit(userId, false);
				actionService.save(action);
				selectedAction = action;
			}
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

	public boolean isEditing()
	{
		return editing;
	}

	public ActionTargetEntity getEditingItem()
	{
		return editingItem;
	}

}
