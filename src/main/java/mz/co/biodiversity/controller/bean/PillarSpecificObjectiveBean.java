package mz.co.biodiversity.controller.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.PillarSpecificObjectiveEntity;
import mz.co.biodiversity.service.IPillarService;
import mz.co.biodiversity.service.IPillarSpecificObjectiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component("pillarSpecificObjectiveBean")
@Scope("session")
public class PillarSpecificObjectiveBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private IPillarSpecificObjectiveService service;

	@Autowired
	private IPillarService pillarService;

	// ---------------------------------------------------------------
	// Pendente = objecto simples em memória. NÃO é entidade JPA.
	// O JPA nunca consegue gravar isto sozinho. Só o confirm() converte
	// para entidade e grava.
	// ---------------------------------------------------------------
	public static class PendingObjective implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String description;
		private Integer year;
		private String status = "ACTIVE";

		public String getDescription()
		{
			return description;
		}

		public void setDescription(String description)
		{
			this.description = description;
		}

		public Integer getYear()
		{
			return year;
		}

		public void setYear(Integer year)
		{
			this.year = year;
		}

		public String getStatus()
		{
			return status;
		}

		public void setStatus(String status)
		{
			this.status = status;
		}
	}

	// Linha que a tabela mostra: ou é um gravado, ou é um pendente
	public static class DisplayRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private PillarSpecificObjectiveEntity entity;
		private PendingObjective pending;

		public DisplayRow(PillarSpecificObjectiveEntity entity)
		{
			this.entity = entity;
		}

		public DisplayRow(PendingObjective pending)
		{
			this.pending = pending;
		}

		public boolean isPending()
		{
			return pending != null;
		}

		public PillarSpecificObjectiveEntity getEntity()
		{
			return entity;
		}

		public PendingObjective getPending()
		{
			return pending;
		}

		public String getDescription()
		{
			return pending != null ? pending.getDescription() : entity.getDescription();
		}

		public Integer getYear()
		{
			return pending != null ? pending.getYear() : entity.getYear();
		}

		public String getStatus()
		{
			return pending != null ? pending.getStatus() : entity.getStatus();
		}
	}

	private Long pillarId;
	private Long loadedPillarId;
	private PillarEntity pillar;

	private List<PillarSpecificObjectiveEntity> items = new ArrayList<>();
	private List<PendingObjective> pendingItems = new ArrayList<>();

	// CORRIGIDO: mudanças em gravados também ficam pendentes até ao Confirmar
	private Map<Long, String> pendingStatusChanges = new HashMap<>();
	private Set<Long> pendingDeletions = new HashSet<>();

	// CORRIGIDO: cache da lista da tabela — não cria DisplayRow novo a cada chamada
	private List<DisplayRow> displayItemsCache = new ArrayList<>();
	private boolean displayItemsDirty = true;

	private PillarSpecificObjectiveEntity selected;
	private String newDescription;

	private long totalCount;
	private long activeCount;
	private long inactiveCount;

	@PostConstruct
	public void init()
	{
		selected = new PillarSpecificObjectiveEntity();
	}

	public void initByPillar()
	{
		if (pillarId == null)
		{
			return;
		}
		// Voltar da confirmação: NÃO limpa os pendentes
		if (loadedPillarId != null && loadedPillarId.equals(pillarId) && pillar != null)
		{
			reloadPersisted();
			return;
		}
		loadedPillarId = pillarId;
		pendingItems = new ArrayList<>();
		pendingStatusChanges = new HashMap<>();
		pendingDeletions = new HashSet<>();
		displayItemsDirty = true;
		selected = new PillarSpecificObjectiveEntity();
		newDescription = null;
		pillar = pillarService.findById(pillarId);
		if (pillar == null)
		{
			return;
		}
		reloadPersisted();
	}

	private void reloadPersisted()
	{
		items = service.findByPillarId(pillarId);
		if (items == null)
		{
			items = new ArrayList<>();
		}
		// Reaplica as mudanças pendentes por cima dos gravados (sem gravar)
		for (PillarSpecificObjectiveEntity e : items)
		{
			if (e.getId() != null && pendingStatusChanges.containsKey(e.getId()))
			{
				e.setStatus(pendingStatusChanges.get(e.getId()));
			}
		}
		displayItemsDirty = true;
		updateCounts();
	}

	private void updateCounts()
	{
		long total = 0;
		long active = 0;
		for (DisplayRow row : getDisplayItems())
		{
			total++;
			if ("ACTIVE".equals(row.getStatus()))
			{
				active++;
			}
		}
		totalCount = total;
		activeCount = active;
		inactiveCount = total - active;
	}

	// CORRIGIDO: usa cache — a mesma lista enquanto nada mudar
	public List<DisplayRow> getDisplayItems()
	{
		if (!displayItemsDirty)
		{
			return displayItemsCache;
		}
		List<DisplayRow> all = new ArrayList<>();
		for (PillarSpecificObjectiveEntity e : items)
		{
			// Gravado marcado para eliminar: não mostra, mas ainda não eliminou
			if (e.getId() != null && pendingDeletions.contains(e.getId()))
			{
				continue;
			}
			all.add(new DisplayRow(e));
		}
		for (PendingObjective p : pendingItems)
		{
			all.add(new DisplayRow(p));
		}
		displayItemsCache = all;
		displayItemsDirty = false;
		return displayItemsCache;
	}

	// SÓ EM MEMÓRIA — cria PendingObjective, NUNCA chama service.save()
	public void add()
	{
		if (pillar == null || pillar.getId() == null)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Pilar em falta", "Selecciona um pilar primeiro.");
			return;
		}
		if ("INACTIVE".equals(pillar.getStatus()))
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Pilar inactivo", "Activa este pilar primeiro para incluir objectivos específicos.");
			return;
		}
		if (newDescription == null || newDescription.trim().isEmpty())
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Descrição em falta", "Escreve o objectivo específico antes de adicionar.");
			return;
		}

		PendingObjective pending = new PendingObjective();
		pending.setDescription(newDescription.trim());
		pending.setYear(OffsetDateTime.now().getYear());
		pending.setStatus("ACTIVE");
		pendingItems.add(pending);

		newDescription = null;
		displayItemsDirty = true;
		updateCounts();
		addMessage(FacesMessage.SEVERITY_INFO, "Adicionado", "Objectivo adicionado. Só será gravado ao confirmar.");
	}

	// CORRIGIDO: NÃO grava. Só muda em memória e guarda a mudança para o confirm().
	public void toggleStatus(DisplayRow row)
	{
		if (row == null)
		{
			return;
		}
		String newStatus = "ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE";
		if (row.isPending())
		{
			row.getPending().setStatus(newStatus);
		} else if (row.getEntity() != null && row.getEntity().getId() != null)
		{
			row.getEntity().setStatus(newStatus);
			pendingStatusChanges.put(row.getEntity().getId(), newStatus);
		}
		displayItemsDirty = true;
		updateCounts();
	}

	// CORRIGIDO: NÃO elimina da base. Só marca para eliminar no confirm().
	public void delete(DisplayRow row)
	{
		if (row == null)
		{
			return;
		}
		if (row.isPending())
		{
			pendingItems.remove(row.getPending());
		} else if (row.getEntity() != null && row.getEntity().getId() != null)
		{
			pendingDeletions.add(row.getEntity().getId());
		}
		displayItemsDirty = true;
		updateCounts();
	}

	public String goBack()
	{
		pendingItems.clear();
		pendingStatusChanges.clear();
		pendingDeletions.clear();
		loadedPillarId = null;
		displayItemsDirty = true;
		return "/pages/planning/pillars?faces-redirect=true";
	}

	// Seguinte -> Confirmação. NÃO grava nada. Só navega.
	public String goToConfirm()
	{
		if (pillarId == null)
		{
			return null;
		}
		// Há alguma coisa para confirmar? Novo, mudança de estado ou eliminação
		boolean hasChanges = !pendingItems.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Adiciona, activa/inactiva ou elimina pelo menos um objectivo.");
			return null;
		}
		return "/pages/planning/pillar-specific-objectives-confirm?faces-redirect=true&pillarId=" + pillarId;
	}

	public String goBackToObjectives()
	{
		if (pillarId == null)
		{
			return "/pages/planning/pillars?faces-redirect=true";
		}
		return "/pages/planning/pillar-specific-objectives?faces-redirect=true&pillarId=" + pillarId;
	}

	// ÚNICO sítio onde se grava na base
	public String confirm()
	{
		boolean hasChanges = !pendingItems.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Não há alterações pendentes.");
			return null;
		}

		// 1. Novos
		for (PendingObjective pending : pendingItems)
		{
			PillarSpecificObjectiveEntity entity = new PillarSpecificObjectiveEntity();
			entity.setPillar(pillar);
			entity.setDescription(pending.getDescription());
			entity.setYear(pending.getYear());
			entity.setStatus(pending.getStatus());
			entity.setCreatedAt(OffsetDateTime.now());
			service.save(entity);
		}

		// 2. Mudanças de estado em gravados
		for (Map.Entry<Long, String> change : pendingStatusChanges.entrySet())
		{
			// Se também está marcado para eliminar, não vale a pena mudar o estado
			if (pendingDeletions.contains(change.getKey()))
			{
				continue;
			}
			PillarSpecificObjectiveEntity entity = service.findById(change.getKey());
			if (entity != null)
			{
				entity.setStatus(change.getValue());
				entity.setUpdatedAt(OffsetDateTime.now());
				service.save(entity);
			}
		}

		// 3. Eliminações de gravados
		for (Long id : pendingDeletions)
		{
			service.delete(id);
		}

		pendingItems.clear();
		pendingStatusChanges.clear();
		pendingDeletions.clear();
		loadedPillarId = null;
		displayItemsDirty = true;
		addMessage(FacesMessage.SEVERITY_INFO, "Confirmado", "Objectivos específicos do pilar gravados com sucesso.");
		return "/pages/planning/pillars?faces-redirect=true";
	}

	private void addMessage(FacesMessage.Severity severity, String summary, String detail)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
	}

	public Long getPillarId()
	{
		return pillarId;
	}

	public void setPillarId(Long pillarId)
	{
		this.pillarId = pillarId;
	}

	public PillarEntity getPillar()
	{
		return pillar;
	}

	public void setPillar(PillarEntity pillar)
	{
		this.pillar = pillar;
	}

	public List<PillarSpecificObjectiveEntity> getItems()
	{
		return items;
	}

	public void setItems(List<PillarSpecificObjectiveEntity> items)
	{
		this.items = items;
	}

	public List<PendingObjective> getPendingItems()
	{
		return pendingItems;
	}

	public void setPendingItems(List<PendingObjective> pendingItems)
	{
		this.pendingItems = pendingItems;
	}

	public PillarSpecificObjectiveEntity getSelected()
	{
		return selected;
	}

	public void setSelected(PillarSpecificObjectiveEntity selected)
	{
		this.selected = selected;
	}

	public String getNewDescription()
	{
		return newDescription;
	}

	public void setNewDescription(String newDescription)
	{
		this.newDescription = newDescription;
	}

	public int getCurrentYear()
	{
		return OffsetDateTime.now().getYear();
	}

	public long getTotalCount()
	{
		return totalCount;
	}

	public long getActiveCount()
	{
		return activeCount;
	}

	public long getInactiveCount()
	{
		return inactiveCount;
	}
}