package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.ProgramResultIndicatorEntity;
import mz.co.biodiversity.model.entity.ResultIndicatorEntity;
import mz.co.biodiversity.service.IProgramResultIndicatorService;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.IResultIndicatorService;

@Component("programResultIndicatorBean")
@Scope("session")
public class ProgramResultIndicatorBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private IProgramResultIndicatorService programResultIndicatorService;
	@Autowired
	private IProgramService programService;
	// ✅ CORRIGIDO: era IProductIndicatorService, agora IResultIndicatorService
	@Autowired
	private IResultIndicatorService resultIndicatorService;

	public static class PendingAssociation implements Serializable
	{
		private static final long serialVersionUID = 1L;
		// ✅ CORRIGIDO: era ProductIndicatorEntity, agora ResultIndicatorEntity
		// ✅ E o campo chama-se resultIndicator, não productIndicator
		private ResultIndicatorEntity resultIndicator;
		private Integer year;
		private String status = "ACTIVE";

		public ResultIndicatorEntity getResultIndicator()
		{
			return resultIndicator;
		}

		public void setResultIndicator(ResultIndicatorEntity resultIndicator)
		{
			this.resultIndicator = resultIndicator;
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
		private ProgramResultIndicatorEntity entity;
		private PendingAssociation pending;

		public DisplayRow(ProgramResultIndicatorEntity entity)
		{
			this.entity = entity;
		}

		public DisplayRow(PendingAssociation pending)
		{
			this.pending = pending;
		}

		public boolean isPending()
		{
			return pending != null;
		}

		public ProgramResultIndicatorEntity getEntity()
		{
			return entity;
		}

		public PendingAssociation getPending()
		{
			return pending;
		}

		// ✅ CORRIGIDO: era getProductIndicator(), agora getResultIndicator()
		public ResultIndicatorEntity getResultIndicator()
		{
			return pending != null ? pending.getResultIndicator() : entity.getResultIndicator();
		}

		public Integer getYear()
		{
			return pending != null ? pending.getYear() : entity.getYear();
		}

		public String getStatus()
		{
			return pending != null ? pending.getStatus() : entity.getStatus();
		}

		public void setStatus(String status)
		{
			if (pending != null)
				pending.setStatus(status);
			else if (entity != null)
				entity.setStatus(status);
		}
	}

	private Long programId;
	private Long loadedProgramId;
	private ProgramEntity program;

	private List<ProgramResultIndicatorEntity> items = new ArrayList<>();

	// Só em memória — grava só no Confirmar
	private Set<Long> newlyAssociatedIds = new HashSet<>();
	private Set<Long> pendingDeletions = new HashSet<>();
	private Map<Long, String> pendingStatusChanges = new HashMap<>();

	// ✅ TUDO ResultIndicatorEntity
	private List<ResultIndicatorEntity> availableIndicators = new ArrayList<>();
	private List<ResultIndicatorEntity> associatedIndicators = new ArrayList<>();
	private ResultIndicatorEntity selectedAvailable;
	private ResultIndicatorEntity selectedAssociated;

	private List<DisplayRow> displayItemsCache = new ArrayList<>();
	private boolean displayItemsDirty = true;

	private long availableCount;
	private long associatedCount;
	private long totalCount;
	private long activeCount;
	private long inactiveCount;

	public void init()
	{
		if (programId == null)
			return;
		if (loadedProgramId != null && loadedProgramId.equals(programId) && program != null)
			return;

		loadedProgramId = programId;
		newlyAssociatedIds = new HashSet<>();
		pendingDeletions = new HashSet<>();
		pendingStatusChanges = new HashMap<>();
		selectedAvailable = null;
		selectedAssociated = null;
		displayItemsDirty = true;

		program = programService.findById(programId).orElse(null);
		if (program == null)
			return;

		items = programResultIndicatorService.findByProgramId(programId);
		if (items == null)
			items = new ArrayList<>();

		// ESQUERDA: TODOS os cadastrados
		// ✅ CORRIGIDO: era productIndicatorService.findAll()
		List<ResultIndicatorEntity> all = resultIndicatorService.findAll();
		if (all == null)
			all = new ArrayList<>();
		availableIndicators = new ArrayList<>(all);

		// DIREITA: só os já associados
		associatedIndicators = new ArrayList<>();
		for (ProgramResultIndicatorEntity e : items)
		{
			if (e.getResultIndicator() != null)
				associatedIndicators.add(e.getResultIndicator());
		}

		// Tira os já associados da esquerda
		associatedIndicators.forEach(ind -> availableIndicators.removeIf(a -> a.getId() != null && a.getId().equals(ind.getId())));

		updateCounts();
	}

	public void initByProgram()
	{
		init();
	}

	private void updateCounts()
	{
		availableCount = availableIndicators != null ? availableIndicators.size() : 0;
		associatedCount = associatedIndicators != null ? associatedIndicators.size() : 0;
		totalCount = availableCount;
		displayItemsDirty = true;
	}

	public List<DisplayRow> getDisplayItems()
	{
		if (!displayItemsDirty)
			return displayItemsCache;
		List<DisplayRow> all = new ArrayList<>();
		for (ProgramResultIndicatorEntity e : items)
		{
			if (e.getId() != null && pendingDeletions.contains(e.getId()))
				continue;
			all.add(new DisplayRow(e));
		}
		// ✅ CORRIGIDO: era ProgramResultIndicatorEntity ind : associatedIndicators
		for (ResultIndicatorEntity ind : associatedIndicators)
		{
			if (ind.getId() != null && newlyAssociatedIds.contains(ind.getId()))
			{
				PendingAssociation p = new PendingAssociation();
				// ✅ CORRIGIDO: era setProductIndicator()
				p.setResultIndicator(ind);
				p.setYear(ind.getYear() != null ? ind.getYear() : OffsetDateTime.now().getYear());
				p.setStatus("ACTIVE");
				all.add(new DisplayRow(p));
			}
		}
		displayItemsCache = all;
		displayItemsDirty = false;

		long active = 0;
		for (DisplayRow row : all)
		{
			if ("ACTIVE".equals(row.getStatus()))
				active++;
		}
		activeCount = active;
		inactiveCount = all.size() - active;
		return displayItemsCache;
	}

	public void associate()
	{
		if (selectedAvailable == null)
		{
			return;
		}
		availableIndicators.remove(selectedAvailable);
		associatedIndicators.add(selectedAvailable);
		newlyAssociatedIds.add(selectedAvailable.getId());
		selectedAvailable = null;
		updateCounts();
	}

	public void removeAssociation()
	{
		if (selectedAssociated == null)
		{
			return;
		}
		associatedIndicators.remove(selectedAssociated);
		availableIndicators.add(selectedAssociated);
		newlyAssociatedIds.remove(selectedAssociated.getId());

		for (ProgramResultIndicatorEntity e : items)
		{
			// ✅ CORRIGIDO: era getProductIndicator()
			if (e.getResultIndicator() != null && e.getResultIndicator().getId() != null && e.getResultIndicator().getId().equals(selectedAssociated.getId())
					&& !newlyAssociatedIds.contains(e.getResultIndicator().getId()))
			{
				pendingDeletions.add(e.getId());
				break;
			}
		}

		selectedAssociated = null;
		updateCounts();
	}

	public void toggleStatus(DisplayRow row)
	{
		if (row == null)
			return;
		String newStatus = "ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE";
		row.setStatus(newStatus);
		if (!row.isPending() && row.getEntity() != null && row.getEntity().getId() != null)
			pendingStatusChanges.put(row.getEntity().getId(), newStatus);
		displayItemsDirty = true;
		getDisplayItems();
	}

	public void delete(DisplayRow row)
	{
		// ✅ CORRIGIDO: era getProductIndicator()
		if (row == null || row.getResultIndicator() == null)
			return;
		Long indicatorId = row.getResultIndicator().getId();
		associatedIndicators.removeIf(ind -> ind.getId() != null && ind.getId().equals(indicatorId));
		if (row.isPending())
		{
			newlyAssociatedIds.remove(indicatorId);
		} else if (row.getEntity() != null && row.getEntity().getId() != null)
		{
			pendingDeletions.add(row.getEntity().getId());
			pendingStatusChanges.remove(row.getEntity().getId());
		}
		boolean inLeft = false;
		// ✅ CORRIGIDO: era ProductIndicatorEntity
		for (ResultIndicatorEntity ind : availableIndicators)
		{
			if (ind.getId() != null && ind.getId().equals(indicatorId))
			{
				inLeft = true;
				break;
			}
		}
		if (!inLeft)
			// ✅ CORRIGIDO: era getProductIndicator()
			availableIndicators.add(row.getResultIndicator());
		displayItemsDirty = true;
		getDisplayItems();
		updateCounts();
	}

	public String closeForm()
	{
		newlyAssociatedIds.clear();
		pendingDeletions.clear();
		pendingStatusChanges.clear();
		loadedProgramId = null;
		displayItemsDirty = true;
		return "/pages/planning/programs?faces-redirect=true";
	}

	public String goBack()
	{
		return closeForm();
	}

	public String goToConfirm()
	{
		if (programId == null)
			return null;
		boolean hasChanges = !newlyAssociatedIds.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges && associatedIndicators.isEmpty())
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Associa pelo menos um indicador.");
			return null;
		}
		return "/pages/planning/program-product-indicator-confirm?faces-redirect=true&programId=" + programId;
	}

	public String goBackToIndicators()
	{
		if (programId == null)
			return "/pages/planning/programs?faces-redirect=true";
		return "/pages/planning/program-product-indicator?faces-redirect=true&programId=" + programId;
	}

	public String confirm()
	{
		boolean hasChanges = !newlyAssociatedIds.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Não há alterações pendentes.");
			return null;
		}
		for (Long indicatorId : newlyAssociatedIds)
		{
			// ✅ CORRIGIDO: era productIndicatorService
			ResultIndicatorEntity indicator = resultIndicatorService.findById(indicatorId);
			if (indicator == null)
				continue;
			ProgramResultIndicatorEntity entity = new ProgramResultIndicatorEntity();
			entity.setProgram(program);
			// ✅ CORRIGIDO: era setProductIndicator()
			entity.setResultIndicator(indicator);
			entity.setYear(indicator.getYear() != null ? indicator.getYear() : OffsetDateTime.now().getYear());
			entity.setStatus("ACTIVE");
			entity.setCreatedAt(OffsetDateTime.now());
			programResultIndicatorService.save(entity);
		}
		for (Map.Entry<Long, String> change : pendingStatusChanges.entrySet())
		{
			if (pendingDeletions.contains(change.getKey()))
				continue;
			// ✅ Aqui mantém, porque este Service devolve Optional
			ProgramResultIndicatorEntity entity = programResultIndicatorService.findById(change.getKey()).orElse(null);
			if (entity != null)
			{
				entity.setStatus(change.getValue());
				entity.setUpdatedAt(OffsetDateTime.now());
				programResultIndicatorService.save(entity);
			}
		}
		for (Long id : pendingDeletions)
			programResultIndicatorService.delete(id);

		newlyAssociatedIds.clear();
		pendingStatusChanges.clear();
		pendingDeletions.clear();
		loadedProgramId = null;
		displayItemsDirty = true;
		addMessage(FacesMessage.SEVERITY_INFO, "Confirmado", "Indicadores de resultado do programa gravados com sucesso.");
		return "/pages/planning/programs?faces-redirect=true";
	}

	private void addMessage(FacesMessage.Severity severity, String summary, String detail)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
	}

	public boolean isHasPendingChanges()
	{
		return (newlyAssociatedIds != null && !newlyAssociatedIds.isEmpty()) || (pendingStatusChanges != null && !pendingStatusChanges.isEmpty())
				|| (pendingDeletions != null && !pendingDeletions.isEmpty());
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

	public List<ProgramResultIndicatorEntity> getItems()
	{
		return items;
	}

	// ✅ CORRIGIDO: getters agora devolvem ResultIndicatorEntity
	public List<ResultIndicatorEntity> getAvailableIndicators()
	{
		return availableIndicators;
	}

	public List<ResultIndicatorEntity> getAssociatedIndicators()
	{
		return associatedIndicators;
	}

	public ResultIndicatorEntity getSelectedAvailable()
	{
		return selectedAvailable;
	}

	public void setSelectedAvailable(ResultIndicatorEntity selectedAvailable)
	{
		this.selectedAvailable = selectedAvailable;
	}

	public ResultIndicatorEntity getSelectedAssociated()
	{
		return selectedAssociated;
	}

	public void setSelectedAssociated(ResultIndicatorEntity selectedAssociated)
	{
		this.selectedAssociated = selectedAssociated;
	}

	public long getAvailableCount()
	{
		return availableCount;
	}

	public long getAssociatedCount()
	{
		return associatedCount;
	}

	public long getTotalCount()
	{
		return totalCount;
	}

	public long getActiveCount()
	{
		getDisplayItems();
		return activeCount;
	}

	public long getInactiveCount()
	{
		getDisplayItems();
		return inactiveCount;
	}
}