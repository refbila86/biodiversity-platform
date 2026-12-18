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
import mz.co.biodiversity.model.entity.InstitutionEntity;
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
	@Autowired
	private IResultIndicatorService resultIndicatorService;
	@Autowired
	private LoggedUserBean loggedUserBean;

	// =====================================================
	// AUTORIZAÇÃO — regra central, no LoggedUserBean
	// =====================================================

	private boolean isAdmin()
	{
		return loggedUserBean != null && loggedUserBean.isLoggedAdmin();
	}

	private Long getProgramInstitutionId()
	{
		if (program == null)
			return null;
		InstitutionEntity inst = program.getResponsibleInstitution();
		if (inst == null)
			inst = program.getInstitution();
		if (inst == null)
			return null;
		try
		{
			inst = (InstitutionEntity) org.hibernate.Hibernate.unproxy(inst);
		} catch (Exception ignored)
		{
		}
		return inst.getId();
	}

	private boolean canAccessProgram()
	{
		if (program == null)
			return false;
		if (isAdmin())
			return true;
		Long myId = loggedUserBean != null ? loggedUserBean.getInstitutionId() : null;
		return myId != null && myId.equals(getProgramInstitutionId());
	}

	// Indicador é da instituição do programa? institution_id é Long, não há getInstitution()
	private boolean indicatorBelongsToProgram(ResultIndicatorEntity indicator)
	{
		if (indicator == null || indicator.getInstitution_id() == null)
			return false;
		Long programInstitutionId = getProgramInstitutionId();
		return programInstitutionId != null && programInstitutionId.equals(indicator.getInstitution_id());
	}

	public static class PendingAssociation implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private ResultIndicatorEntity resultIndicator;
		private Integer year;
		private String status = "ACTIVE";

		public ResultIndicatorEntity getResultIndicator() { return resultIndicator; }
		public void setResultIndicator(ResultIndicatorEntity resultIndicator) { this.resultIndicator = resultIndicator; }
		public Integer getYear() { return year; }
		public void setYear(Integer year) { this.year = year; }
		public String getStatus() { return status; }
		public void setStatus(String status) { this.status = status; }
	}

	public static class DisplayRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private ProgramResultIndicatorEntity entity;
		private PendingAssociation pending;

		public DisplayRow(ProgramResultIndicatorEntity entity) { this.entity = entity; }
		public DisplayRow(PendingAssociation pending) { this.pending = pending; }

		public boolean isPending() { return pending != null; }
		public ProgramResultIndicatorEntity getEntity() { return entity; }
		public PendingAssociation getPending() { return pending; }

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

	private Set<Long> newlyAssociatedIds = new HashSet<>();
	private Set<Long> pendingDeletions = new HashSet<>();
	private Map<Long, String> pendingStatusChanges = new HashMap<>();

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

		// Não deixa abrir programa de outra instituição pelo URL
		if (!canAccessProgram())
		{
			program = null;
			items = new ArrayList<>();
			availableIndicators = new ArrayList<>();
			associatedIndicators = new ArrayList<>();
			updateCounts();
			addMessage(FacesMessage.SEVERITY_ERROR, "Acesso negado", "Este programa não pertence à sua instituição.");
			return;
		}

		items = programResultIndicatorService.findByProgramId(programId);
		if (items == null)
			items = new ArrayList<>();

		// Disponíveis = só indicadores DA INSTITUIÇÃO DO PROGRAMA
		List<ResultIndicatorEntity> all = resultIndicatorService.findAll();
		if (all == null)
			all = new ArrayList<>();

		availableIndicators = new ArrayList<>();
		for (ResultIndicatorEntity ind : all)
		{
			if (indicatorBelongsToProgram(ind))
				availableIndicators.add(ind);
		}

		associatedIndicators = new ArrayList<>();
		for (ProgramResultIndicatorEntity e : items)
		{
			if (e.getResultIndicator() != null)
				associatedIndicators.add(e.getResultIndicator());
		}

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
		totalCount = availableCount + associatedCount;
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
		for (ResultIndicatorEntity ind : associatedIndicators)
		{
			if (ind.getId() != null && newlyAssociatedIds.contains(ind.getId()))
			{
				PendingAssociation p = new PendingAssociation();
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
		if (!canAccessProgram() || selectedAvailable == null || !indicatorBelongsToProgram(selectedAvailable))
			return;
		availableIndicators.remove(selectedAvailable);
		associatedIndicators.add(selectedAvailable);
		newlyAssociatedIds.add(selectedAvailable.getId());
		selectedAvailable = null;
		updateCounts();
	}

	public void removeAssociation()
	{
		if (!canAccessProgram() || selectedAssociated == null)
			return;
		associatedIndicators.remove(selectedAssociated);

		// Só volta para os disponíveis se for da instituição do programa
		if (indicatorBelongsToProgram(selectedAssociated))
			availableIndicators.add(selectedAssociated);

		newlyAssociatedIds.remove(selectedAssociated.getId());

		for (ProgramResultIndicatorEntity e : items)
		{
			if (e.getResultIndicator() != null && e.getResultIndicator().getId() != null
					&& e.getResultIndicator().getId().equals(selectedAssociated.getId())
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
		if (!canAccessProgram() || row == null)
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
		if (!canAccessProgram() || row == null || row.getResultIndicator() == null)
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
		for (ResultIndicatorEntity ind : availableIndicators)
		{
			if (ind.getId() != null && ind.getId().equals(indicatorId))
			{
				inLeft = true;
				break;
			}
		}
		// Só volta para os disponíveis se for da instituição do programa
		if (!inLeft && indicatorBelongsToProgram(row.getResultIndicator()))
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
		if (!canAccessProgram())
			return null;
		if (associatedCount == 0)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Associa pelo menos um indicador antes de continuar."));
			return null;
		}
		return "/pages/planning/program-result-indicator-confirm?faces-redirect=true&programId=" + programId;
	}

	public String goBackToIndicators()
	{
		if (programId == null)
			return "/pages/planning/programs?faces-redirect=true";
		return "/pages/planning/program-result-indicator?faces-redirect=true&programId=" + programId;
	}

	public String confirm()
	{
		if (program == null || !canAccessProgram())
			return null;

		boolean hasChanges = !newlyAssociatedIds.isEmpty() || !pendingStatusChanges.isEmpty() || !pendingDeletions.isEmpty();
		if (!hasChanges)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Nada para confirmar", "Não há alterações pendentes.");
			return null;
		}
		for (Long indicatorId : newlyAssociatedIds)
		{
			ResultIndicatorEntity indicator = resultIndicatorService.findById(indicatorId);
			if (indicator == null)
				continue;

			// Bloqueia indicador de outra instituição
			if (!indicatorBelongsToProgram(indicator))
				continue;

			ProgramResultIndicatorEntity entity = new ProgramResultIndicatorEntity();
			entity.setProgram(program);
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
		return (newlyAssociatedIds != null && !newlyAssociatedIds.isEmpty())
				|| (pendingStatusChanges != null && !pendingStatusChanges.isEmpty())
				|| (pendingDeletions != null && !pendingDeletions.isEmpty());
	}

	public Long getProgramId() { return programId; }
	public void setProgramId(Long programId) { this.programId = programId; }
	public ProgramEntity getProgram() { return program; }
	public void setProgram(ProgramEntity program) { this.program = program; }
	public List<ProgramResultIndicatorEntity> getItems() { return items; }
	public List<ResultIndicatorEntity> getAvailableIndicators() { return availableIndicators; }
	public List<ResultIndicatorEntity> getAssociatedIndicators() { return associatedIndicators; }
	public ResultIndicatorEntity getSelectedAvailable() { return selectedAvailable; }
	public void setSelectedAvailable(ResultIndicatorEntity selectedAvailable) { this.selectedAvailable = selectedAvailable; }
	public ResultIndicatorEntity getSelectedAssociated() { return selectedAssociated; }
	public void setSelectedAssociated(ResultIndicatorEntity selectedAssociated) { this.selectedAssociated = selectedAssociated; }
	public long getAvailableCount() { return availableCount; }
	public long getAssociatedCount() { return associatedCount; }
	public long getTotalCount() { return totalCount; }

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