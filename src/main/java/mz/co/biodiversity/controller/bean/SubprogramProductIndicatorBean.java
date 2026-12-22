package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.service.IProductIndicatorService;
import mz.co.biodiversity.service.ISubprogramProductIndicatorService;
import mz.co.biodiversity.service.ISubprogramService;

@Component
@Scope("session")
public class SubprogramProductIndicatorBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private ISubprogramProductIndicatorService service;

	@Autowired
	private ISubprogramService subprogramService;

	@Autowired
	private IProductIndicatorService productIndicatorService;

	@Autowired
	private LoggedUserBean loggedUserBean;

	private SubprogramEntity subprogram;
	private Long subprogramId;
	private Long loadedSubprogramId;

	private List<ProductIndicatorEntity> availableIndicators = new ArrayList<>();
	private List<ProductIndicatorEntity> associatedIndicators = new ArrayList<>();
	private List<ProductIndicatorEntity> selectedAvailable = new ArrayList<>();
	private List<ProductIndicatorEntity> selectedAssociated = new ArrayList<>();

	private List<ProductIndicatorEntity> filteredAvailable;
	private List<ProductIndicatorEntity> filteredAssociated;

	// =====================================================
	// AUTORIZAÇÃO — regra central, no LoggedUserBean
	// =====================================================

	// Administrador da 35A000141 vê tudo e de todos.
	// Editor da 35A000141 e os demais vêem só deles.
	private boolean isAdmin()
	{
		return loggedUserBean != null && loggedUserBean.isLoggedAdmin();
	}

	private Long getMyInstitutionId()
	{
		return loggedUserBean != null ? loggedUserBean.getInstitutionId() : null;
	}

	// Instituição do subprograma = instituição do Programa dele
	private Long getSubprogramInstitutionId()
	{
		if (subprogram == null || subprogram.getProgram() == null)
			return null;
		ProgramEntity program = subprogram.getProgram();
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

	// Utilizador pode mexer neste subprograma?
	private boolean canAccessSubprogram()
	{
		if (subprogram == null)
			return false;
		if (isAdmin())
			return true;
		Long myId = getMyInstitutionId();
		return myId != null && myId.equals(getSubprogramInstitutionId());
	}

	// REGRA: Administrador da 35A000141 vê TODOS os indicadores de produto.
	// Os outros só vêem os da sua instituição.
	private boolean canSeeIndicator(ProductIndicatorEntity indicator)
	{
		if (indicator == null)
			return false;
		if (isAdmin())
			return true;
		Long myId = getMyInstitutionId();
		return myId != null && myId.equals(indicator.getInstitution_id());
	}

	// Chamado pela página com ?subprogramId=
	public void init()
	{
		if (subprogramId == null)
			return;
		// Cache: se já carregou este subprograma, mantém o que foi passado
		// entre listas. É isto que permite ir à confirmação e voltar.
		if (loadedSubprogramId != null && loadedSubprogramId.equals(subprogramId) && subprogram != null
				&& getTotalCount() > 0)
			return;

		loadedSubprogramId = subprogramId;
		selectedAvailable = new ArrayList<>();
		selectedAssociated = new ArrayList<>();
		filteredAvailable = null;
		filteredAssociated = null;

		subprogram = subprogramService.findById(subprogramId);

		// Não deixa abrir subprograma de outra instituição pelo URL
		if (subprogram != null && !canAccessSubprogram())
		{
			subprogram = null;
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Acesso negado", "Este subprograma não pertence à sua instituição."));
		}

		reloadLists();
	}

	private void reloadLists()
	{
		availableIndicators = new ArrayList<>();
		associatedIndicators = new ArrayList<>();
		displayItems = new ArrayList<>();
		if (subprogram == null)
			return;

		// Associados = os que já têm registo na tabela de ligação
		List<SubprogramProductIndicatorEntity> links = service.findBySubprogram(subprogram.getId());
		if (links == null)
			links = new ArrayList<>();
		List<Long> associatedIds = new ArrayList<>();
		for (SubprogramProductIndicatorEntity link : links)
		{
			if (link.getProductIndicator() != null)
			{
				associatedIndicators.add(link.getProductIndicator());
				associatedIds.add(link.getProductIndicator().getId());
			}
		}

		// Disponíveis = activos que o utilizador pode ver
		// MENOS os já associados
		List<ProductIndicatorEntity> all = productIndicatorService.findByActive(true);
		if (all == null)
			all = new ArrayList<>();
		for (ProductIndicatorEntity ind : all)
		{
			if (!associatedIds.contains(ind.getId()) && canSeeIndicator(ind))
				availableIndicators.add(ind);
		}
	}

	public String formatDate(java.time.LocalDate date)
	{
		if (date == null)
			return "—";
		return date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	private void clearFilters()
	{
		filteredAvailable = null;
		filteredAssociated = null;
		displayItems = new ArrayList<>();
	}

	// > Passa os seleccionados para a direita — NÃO grava
	public void associate()
	{
		if (!canAccessSubprogram() || selectedAvailable == null || selectedAvailable.isEmpty())
			return;
		for (ProductIndicatorEntity ind : new ArrayList<>(selectedAvailable))
		{
			if (!canSeeIndicator(ind))
				continue;
			availableIndicators.remove(ind);
			associatedIndicators.add(ind);
		}
		selectedAvailable = new ArrayList<>();
		clearFilters();
	}

	// >> Passa todos para a direita — NÃO grava
	public void associateAll()
	{
		if (!canAccessSubprogram() || availableIndicators == null || availableIndicators.isEmpty())
			return;
		for (ProductIndicatorEntity ind : new ArrayList<>(availableIndicators))
		{
			if (!canSeeIndicator(ind))
				continue;
			associatedIndicators.add(ind);
		}
		availableIndicators.clear();
		selectedAvailable = new ArrayList<>();
		clearFilters();
	}

	// < Passa os seleccionados de volta para a esquerda — NÃO grava
	public void removeAssociation()
	{
		if (!canAccessSubprogram() || selectedAssociated == null || selectedAssociated.isEmpty())
			return;
		for (ProductIndicatorEntity ind : new ArrayList<>(selectedAssociated))
		{
			associatedIndicators.remove(ind);
			if (canSeeIndicator(ind))
				availableIndicators.add(ind);
		}
		selectedAssociated = new ArrayList<>();
		clearFilters();
	}

	// << Passa todos de volta para a esquerda — NÃO grava
	public void removeAllAssociations()
	{
		if (!canAccessSubprogram() || associatedIndicators == null || associatedIndicators.isEmpty())
			return;
		for (ProductIndicatorEntity ind : new ArrayList<>(associatedIndicators))
		{
			if (canSeeIndicator(ind))
				availableIndicators.add(ind);
		}
		associatedIndicators.clear();
		selectedAssociated = new ArrayList<>();
		clearFilters();
	}

	// SÓ AQUI é que grava — chamado na tela de confirmação
	public String confirmAndSave()
	{
		if (subprogram == null || !canAccessSubprogram())
			return null;
		try
		{
			List<SubprogramProductIndicatorEntity> existing = service.findBySubprogram(subprogram.getId());
			if (existing == null)
				existing = new ArrayList<>();

			// 1. Apaga os que foram removidos na grelha
			for (SubprogramProductIndicatorEntity link : existing)
			{
				if (link.getProductIndicator() == null)
					continue;
				boolean stillAssociated = associatedIndicators.stream()
						.anyMatch(ind -> ind.getId() != null && ind.getId().equals(link.getProductIndicator().getId()));
				if (!stillAssociated)
					service.deleteById(link.getId());
			}

			// 2. Grava os novos que ainda não estavam na base
			for (ProductIndicatorEntity ind : associatedIndicators)
			{
				if (!canSeeIndicator(ind))
					continue;

				boolean alreadyExists = existing.stream().anyMatch(link -> link.getProductIndicator() != null
						&& ind.getId() != null && ind.getId().equals(link.getProductIndicator().getId()));
				if (!alreadyExists)
				{
					SubprogramProductIndicatorEntity link = new SubprogramProductIndicatorEntity();
					link.setSubprogram(subprogram);
					link.setProductIndicator(ind);
					link.setActive(true);
					link.setYear(java.time.LocalDate.now().getYear());
					service.save(link);
				}
			}

			loadedSubprogramId = null;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Indicadores gravados com sucesso."));
			return "/pages/planning/subprograms?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao gravar: " + e.getMessage()));
			return null;
		}
	}

	// ===== Para a tela de confirmação — igual ao ProgramResultIndicator =====

	public static class DisplayItem implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private ProductIndicatorEntity productIndicator;
		private Integer year;
		private String status = "ACTIVE";
		private boolean pending;

		public ProductIndicatorEntity getProductIndicator() { return productIndicator; }
		public void setProductIndicator(ProductIndicatorEntity productIndicator) { this.productIndicator = productIndicator; }
		public Integer getYear() { return year; }
		public void setYear(Integer year) { this.year = year; }
		public String getStatus() { return status; }
		public void setStatus(String status) { this.status = status; }
		public boolean isPending() { return pending; }
		public void setPending(boolean pending) { this.pending = pending; }
	}

	private List<DisplayItem> displayItems = new ArrayList<>();

	public List<DisplayItem> getDisplayItems()
	{
		if (displayItems == null || displayItems.size() != getAssociatedCount())
			rebuildDisplayItems();
		return displayItems;
	}

	private void rebuildDisplayItems()
	{
		displayItems = new ArrayList<>();
		if (associatedIndicators == null)
			return;
		List<SubprogramProductIndicatorEntity> existing = subprogram != null ? service.findBySubprogram(subprogram.getId()) : new ArrayList<>();
		if (existing == null)
			existing = new ArrayList<>();
		for (ProductIndicatorEntity ind : associatedIndicators)
		{
			DisplayItem item = new DisplayItem();
			item.setProductIndicator(ind);
			item.setYear(ind.getYear());
			item.setStatus("ACTIVE");
			boolean alreadyInDb = existing.stream().anyMatch(l -> l.getProductIndicator() != null
					&& ind.getId() != null && ind.getId().equals(l.getProductIndicator().getId()));
			item.setPending(!alreadyInDb);
			displayItems.add(item);
		}
	}

	public int getActiveCount()
	{
		return (int) getDisplayItems().stream().filter(i -> "ACTIVE".equals(i.getStatus())).count();
	}

	public int getInactiveCount()
	{
		return (int) getDisplayItems().stream().filter(i -> !"ACTIVE".equals(i.getStatus())).count();
	}

	public void toggleStatus(DisplayItem row)
	{
		if (!canAccessSubprogram() || row == null)
			return;
		row.setStatus("ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE");
	}

	public void delete(DisplayItem row)
	{
		if (!canAccessSubprogram() || row == null)
			return;
		displayItems.remove(row);
		associatedIndicators.remove(row.getProductIndicator());

		if (canSeeIndicator(row.getProductIndicator()))
			availableIndicators.add(row.getProductIndicator());
		clearFilters();
	}

	public String goBackToIndicators()
	{
		if (subprogramId == null && subprogram != null)
			subprogramId = subprogram.getId();
		return "/pages/planning/subprogram-product-indicator?subprogramId=" + subprogramId + "&faces-redirect=true";
	}

	public String confirm()
	{
		return confirmAndSave();
	}

	// Próximo: só navega para a confirmação — NÃO grava
	public String goToConfirm()
	{
		if (!canAccessSubprogram())
			return null;
		if (associatedIndicators == null || associatedIndicators.isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Associa pelo menos um indicador antes de continuar."));
			return null;
		}
		return "/pages/planning/subprogram-product-indicator-confirm?faces-redirect=true";
	}

	public String closeForm()
	{
		loadedSubprogramId = null;
		selectedAvailable = new ArrayList<>();
		selectedAssociated = new ArrayList<>();
		return "/pages/planning/subprograms?faces-redirect=true";
	}

	public int getAvailableCount()
	{
		return availableIndicators == null ? 0 : availableIndicators.size();
	}

	public int getAssociatedCount()
	{
		return associatedIndicators == null ? 0 : associatedIndicators.size();
	}

	public int getTotalCount()
	{
		return getAvailableCount() + getAssociatedCount();
	}

	// Getters / Setters
	public SubprogramEntity getSubprogram() { return subprogram; }
	public void setSubprogram(SubprogramEntity subprogram) { this.subprogram = subprogram; }
	public Long getSubprogramId() { return subprogramId; }
	public void setSubprogramId(Long subprogramId) { this.subprogramId = subprogramId; }
	public List<ProductIndicatorEntity> getAvailableIndicators() { return availableIndicators; }
	public void setAvailableIndicators(List<ProductIndicatorEntity> availableIndicators) { this.availableIndicators = availableIndicators; }
	public List<ProductIndicatorEntity> getAssociatedIndicators() { return associatedIndicators; }
	public void setAssociatedIndicators(List<ProductIndicatorEntity> associatedIndicators) { this.associatedIndicators = associatedIndicators; }
	public List<ProductIndicatorEntity> getSelectedAvailable() { return selectedAvailable; }
	public void setSelectedAvailable(List<ProductIndicatorEntity> selectedAvailable) { this.selectedAvailable = selectedAvailable; }
	public List<ProductIndicatorEntity> getSelectedAssociated() { return selectedAssociated; }
	public void setSelectedAssociated(List<ProductIndicatorEntity> selectedAssociated) { this.selectedAssociated = selectedAssociated; }
	public List<ProductIndicatorEntity> getFilteredAvailable() { return filteredAvailable; }
	public void setFilteredAvailable(List<ProductIndicatorEntity> filteredAvailable) { this.filteredAvailable = filteredAvailable; }
	public List<ProductIndicatorEntity> getFilteredAssociated() { return filteredAssociated; }
	public void setFilteredAssociated(List<ProductIndicatorEntity> filteredAssociated) { this.filteredAssociated = filteredAssociated; }
}