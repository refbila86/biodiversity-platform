package mz.co.biodiversity.controller.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.ProgramProductIndicatorEntity;
import mz.co.biodiversity.service.IProductIndicatorService;
import mz.co.biodiversity.service.IProgramProductIndicatorService;
import mz.co.biodiversity.service.IProgramService;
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

@Component("programProductIndicatorBean")
@Scope("session")
public class ProgramProductIndicatorBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private IProgramProductIndicatorService service;
	@Autowired
	private IProgramService programService;
	@Autowired
	private IProductIndicatorService productIndicatorService;

	public static class PendingAssociation implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private ProductIndicatorEntity productIndicator;
		private Integer year;
		private String status = "ACTIVE";

		public ProductIndicatorEntity getProductIndicator()
		{
			return productIndicator;
		}

		public void setProductIndicator(ProductIndicatorEntity productIndicator)
		{
			this.productIndicator = productIndicator;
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
		private ProgramProductIndicatorEntity entity;
		private PendingAssociation pending;

		public DisplayRow(ProgramProductIndicatorEntity entity)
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

		public ProgramProductIndicatorEntity getEntity()
		{
			return entity;
		}

		public PendingAssociation getPending()
		{
			return pending;
		}

		public ProductIndicatorEntity getProductIndicator()
		{
			return pending != null ? pending.getProductIndicator() : entity.getProductIndicator();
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

	private List<ProgramProductIndicatorEntity> items = new ArrayList<>();

	// Só em memória — grava só no Confirmar
	private Set<Long> newlyAssociatedIds = new HashSet<>();
	private Set<Long> pendingDeletions = new HashSet<>();
	private Map<Long, String> pendingStatusChanges = new HashMap<>();

	private List<ProductIndicatorEntity> availableIndicators = new ArrayList<>();
	private List<ProductIndicatorEntity> associatedIndicators = new ArrayList<>();
	private ProductIndicatorEntity selectedAvailable;
	private ProductIndicatorEntity selectedAssociated;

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

		items = service.findByProgramId(programId);
		if (items == null)
			items = new ArrayList<>();

		// ESQUERDA: TODOS os cadastrados
		List<ProductIndicatorEntity> all = productIndicatorService.findAll();
		if (all == null)
			all = new ArrayList<>();
		availableIndicators = new ArrayList<>(all);

		// DIREITA: só os já associados
		associatedIndicators = new ArrayList<>();
		for (ProgramProductIndicatorEntity e : items)
		{
			if (e.getProductIndicator() != null)
				associatedIndicators.add(e.getProductIndicator());
		}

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
		for (ProgramProductIndicatorEntity e : items)
		{
			if (e.getId() != null && pendingDeletions.contains(e.getId()))
				continue;
			all.add(new DisplayRow(e));
		}
		for (ProductIndicatorEntity ind : associatedIndicators)
		{
			if (ind.getId() != null && newlyAssociatedIds.contains(ind.getId()))
			{
				PendingAssociation p = new PendingAssociation();
				p.setProductIndicator(ind);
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
		// Tira da esquerda, mete na direita — SÓ EM MEMÓRIA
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
		// Tira da direita, devolve para a esquerda — SÓ EM MEMÓRIA
		associatedIndicators.remove(selectedAssociated);
		availableIndicators.add(selectedAssociated);
		newlyAssociatedIds.remove(selectedAssociated.getId());

		// Se já estava gravado na BD, marca para apagar no Confirmar
		for (ProgramProductIndicatorEntity e : items)
		{
			if (e.getProductIndicator() != null && e.getProductIndicator().getId() != null && e.getProductIndicator().getId().equals(selectedAssociated.getId())
					&& !newlyAssociatedIds.contains(e.getProductIndicator().getId()))
			{
				pendingDeletions.add(e.getId());
				break;
			}
		}

		selectedAssociated = null;
		updateCounts();
	}

	// Confirm — só edição: activar/inactivar + eliminar
	public void toggleStatus(DisplayRow row)
	{
		if (row == null)
			return;
		String newStatus = "ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE";
		row.setStatus(newStatus);
		if (!row.isPending() && row.getEntity() != null && row.getEntity().getId() != null)
			pendingStatusChanges.put(row.getEntity().getId(), newStatus);
		displayItemsDirty = true;
		// Força recalcular os contadores da confirm
		getDisplayItems();
	}

	public void delete(DisplayRow row)
	{
		if (row == null || row.getProductIndicator() == null)
			return;
		Long indicatorId = row.getProductIndicator().getId();
		// Tira da direita
		associatedIndicators.removeIf(ind -> ind.getId() != null && ind.getId().equals(indicatorId));
		if (row.isPending())
		{
			newlyAssociatedIds.remove(indicatorId);
		} else if (row.getEntity() != null && row.getEntity().getId() != null)
		{
			pendingDeletions.add(row.getEntity().getId());
			pendingStatusChanges.remove(row.getEntity().getId());
		}
		// Devolve para a esquerda (se não estiver lá)
		boolean inLeft = false;
		for (ProductIndicatorEntity ind : availableIndicators)
		{
			if (ind.getId() != null && ind.getId().equals(indicatorId))
			{
				inLeft = true;
				break;
			}
		}
		if (!inLeft)
			availableIndicators.add(row.getProductIndicator());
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
		// Se não há mudanças mas já há associados, deixa ir para a confirm ver/editar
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
			ProductIndicatorEntity indicator = productIndicatorService.findById(indicatorId);
			if (indicator == null)
				continue;
			ProgramProductIndicatorEntity entity = new ProgramProductIndicatorEntity();
			entity.setProgram(program);
			entity.setProductIndicator(indicator);
			entity.setYear(indicator.getYear() != null ? indicator.getYear() : OffsetDateTime.now().getYear());
			entity.setStatus("ACTIVE");
			entity.setCreatedAt(OffsetDateTime.now());
			service.save(entity);
		}
		for (Map.Entry<Long, String> change : pendingStatusChanges.entrySet())
		{
			if (pendingDeletions.contains(change.getKey()))
				continue;
			ProgramProductIndicatorEntity entity = service.findById(change.getKey());
			if (entity != null)
			{
				entity.setStatus(change.getValue());
				entity.setUpdatedAt(OffsetDateTime.now());
				service.save(entity);
			}
		}
		for (Long id : pendingDeletions)
			service.delete(id);

		newlyAssociatedIds.clear();
		pendingStatusChanges.clear();
		pendingDeletions.clear();
		loadedProgramId = null;
		displayItemsDirty = true;
		addMessage(FacesMessage.SEVERITY_INFO, "Confirmado", "Indicadores de produto do programa gravados com sucesso.");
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

	public List<ProgramProductIndicatorEntity> getItems()
	{
		return items;
	}

	public List<ProductIndicatorEntity> getAvailableIndicators()
	{
		return availableIndicators;
	}

	public List<ProductIndicatorEntity> getAssociatedIndicators()
	{
		return associatedIndicators;
	}

	public ProductIndicatorEntity getSelectedAvailable()
	{
		return selectedAvailable;
	}

	public void setSelectedAvailable(ProductIndicatorEntity selectedAvailable)
	{
		this.selectedAvailable = selectedAvailable;
	}

	public ProductIndicatorEntity getSelectedAssociated()
	{
		return selectedAssociated;
	}

	public void setSelectedAssociated(ProductIndicatorEntity selectedAssociated)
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