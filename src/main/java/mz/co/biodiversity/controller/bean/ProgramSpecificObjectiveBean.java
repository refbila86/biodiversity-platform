package mz.co.biodiversity.controller.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.IProgramSpecificObjectiveService;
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

@Component("programSpecificObjectiveBean")
@Scope("session")
public class ProgramSpecificObjectiveBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private IProgramSpecificObjectiveService service;
	@Autowired
	private IProgramService programService;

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

	public static class DisplayRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private ProgramSpecificObjectiveEntity entity;
		private PendingObjective pending;

		public DisplayRow(ProgramSpecificObjectiveEntity entity)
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

		public ProgramSpecificObjectiveEntity getEntity()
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

	private Long programId;
	private Long loadedProgramId;
	private ProgramEntity program;
	private List<ProgramSpecificObjectiveEntity> items = new ArrayList<>();
	private List<PendingObjective> pendingItems = new ArrayList<>();
	private Map<Long, String> pendingStatusChanges = new HashMap<>();
	private Set<Long> pendingDeletions = new HashSet<>();
	private List<DisplayRow> displayItemsCache = new ArrayList<>();
	private boolean displayItemsDirty = true;
	private ProgramSpecificObjectiveEntity selected;
	private String newDescription;
	private long totalCount;
	private long activeCount;
	private long inactiveCount;

	@PostConstruct
	public void init()
	{
		selected = new ProgramSpecificObjectiveEntity();
	}

	public void initByProgram()
	{
		if (programId == null)
			return;
		if (loadedProgramId != null && loadedProgramId.equals(programId) && program != null)
		{
			reloadPersisted();
			return;
		}
		loadedProgramId = programId;
		pendingItems = new ArrayList<>();
		pendingStatusChanges = new HashMap<>();
		pendingDeletions = new HashSet<>();
		displayItemsDirty = true;
		selected = new ProgramSpecificObjectiveEntity();
		newDescription = null;
		// ✅ CORRIGIDO — findById devolve Optional, não ProgramEntity
		program = programService.findById(programId).orElse(null);
		if (program == null)
			return;
		reloadPersisted();
	}

	private void reloadPersisted()
	{
		items = service.findByProgramId(programId);
		if (items == null)
			items = new ArrayList<>();
		for (ProgramSpecificObjectiveEntity e : items)
		{
			if (e.getId() != null && pendingStatusChanges.containsKey(e.getId()))
				e.setStatus(pendingStatusChanges.get(e.getId()));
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
				active++;
		}
		totalCount = total;
		activeCount = active;
		inactiveCount = total - active;
	}

	public List<DisplayRow> getDisplayItems()
	{
		if (!displayItemsDirty)
			return displayItemsCache;
		List<DisplayRow> all = new ArrayList<>();
		for (ProgramSpecificObjectiveEntity e : items)
		{
			if (e.getId() != null && pendingDeletions.contains(e.getId()))
				continue;
			all.add(new DisplayRow(e));
		}
		for (PendingObjective p : pendingItems)
			all.add(new DisplayRow(p));
		displayItemsCache = all;
		displayItemsDirty = false;
		return displayItemsCache;
	}

	public void add()
	{
		if (program == null || program.getId() == null)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Programa em falta", "Selecciona um programa primeiro.");
			return;
		}
		if ("INACTIVE".equals(program.getStatus()))
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Programa inactivo", "Activa este programa primeiro.");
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

	public void toggleStatus(DisplayRow row)
	{
		if (row == null)
			return;
		String newStatus = "ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE";
		if (row.isPending())
			row.getPending().setStatus(newStatus);
		else if (row.getEntity() != null && row.getEntity().getId() != null)
		{
			row.getEntity().setStatus(newStatus);
			pendingStatusChanges.put(row.getEntity().getId(), newStatus);
		}
		displayItemsDirty = true;
		updateCounts();
	}

	public void delete(DisplayRow row)
	{
		if (row == null)
			return;
		if (row.isPending())
			pendingItems.remove(row.getPending());
		else if (row.getEntity() != null && row.getEntity().getId() != null)
			pendingDeletions.add(row.getEntity().getId());
		displayItemsDirty = true;
		updateCounts();
	}

	public String goBack()
	{
		pendingItems.clear();
		pendingStatusChanges.clear();
		pendingDeletions.clear();
		loadedProgramId = null;
		displayItemsDirty = true;
		return "/pages/planning/programs?faces-redirect=true";
	}

	// ✅ CORRIGIDO — chama a página correcta
	public String goToConfirm()
	{
		if (programId == null)
			return null;
		boolean hasChanges = !pendingItems.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Adiciona, activa/inactiva ou elimina pelo menos um objectivo.");
			return null;
		}
		return "/pages/planning/program-specific-objectives-confirm?faces-redirect=true&programId=" + programId;
	}

	// ✅ CORRIGIDO — chama a página correcta
	public String goBackToObjectives()
	{
		if (programId == null)
			return "/pages/planning/programs?faces-redirect=true";
		return "/pages/planning/program-specific-objectives?faces-redirect=true&programId=" + programId;
	}

	public String confirm()
	{
		boolean hasChanges = !pendingItems.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Não há alterações pendentes.");
			return null;
		}
		// ✅ SÓ os específicos gravam aqui — o Geral já foi gravado na criação do
		// programa
		for (PendingObjective pending : pendingItems)
		{
			ProgramSpecificObjectiveEntity entity = new ProgramSpecificObjectiveEntity();
			entity.setProgram(program);
			entity.setDescription(pending.getDescription());
			entity.setYear(pending.getYear());
			entity.setStatus(pending.getStatus());
			entity.setCreatedAt(OffsetDateTime.now());
			service.save(entity);
		}
		for (Map.Entry<Long, String> change : pendingStatusChanges.entrySet())
		{
			if (pendingDeletions.contains(change.getKey()))
				continue;
			ProgramSpecificObjectiveEntity entity = service.findById(change.getKey());
			if (entity != null)
			{
				entity.setStatus(change.getValue());
				entity.setUpdatedAt(OffsetDateTime.now());
				service.save(entity);
			}
		}
		for (Long id : pendingDeletions)
			service.delete(id);
		pendingItems.clear();
		pendingStatusChanges.clear();
		pendingDeletions.clear();
		loadedProgramId = null;
		displayItemsDirty = true;
		addMessage(FacesMessage.SEVERITY_INFO, "Confirmado", "Objectivos específicos do programa gravados com sucesso.");
		return "/pages/planning/programs?faces-redirect=true";
	}

	private void addMessage(FacesMessage.Severity severity, String summary, String detail)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
	}

	public Long getProgramId()
	{
		return programId;
	}

	public void setProgramId(Long programId)
	{
		this.programId = programId;
	}

	public ProgramEntity getProgram()
	{
		return program;
	}

	public void setProgram(ProgramEntity program)
	{
		this.program = program;
	}

	public List<ProgramSpecificObjectiveEntity> getItems()
	{
		return items;
	}

	public void setItems(List<ProgramSpecificObjectiveEntity> items)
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

	public ProgramSpecificObjectiveEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ProgramSpecificObjectiveEntity selected)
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