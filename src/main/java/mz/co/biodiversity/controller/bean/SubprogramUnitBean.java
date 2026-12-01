package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.primefaces.event.TransferEvent;
import org.primefaces.model.DualListModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.ISubprogramService;
import mz.co.biodiversity.service.ISubprogramUnitService;
import mz.co.biodiversity.service.IUserAccountService;

@Component
@Scope("session")
public class SubprogramUnitBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private ISubprogramUnitService subprogramUnitService;

	@Autowired
	private ISubprogramService subprogramService;

	@Autowired
	private IInstitutionService institutionService;
	
	@Autowired
	private IUserAccountService userAccountService;

	private Long subprogramId;
	private SubprogramEntity subprogram;
	private List<InstitutionEntity> allInstitutions = new ArrayList<>();
	private List<SubprogramUnitEntity> displayItems = new ArrayList<>();

	// Checks do dataTable
	private List<Long> selectedInstitutionIds = new ArrayList<>();

	// PickList com String — sem converter, o JSF já sabe converter String
	private DualListModel<String> pickList = new DualListModel<>(new ArrayList<>(), new ArrayList<>());

	public void init()
	{
		if (subprogramId == null)
			return;

		subprogram = subprogramService.findById(subprogramId);
		if (subprogram == null)
			subprogram = new SubprogramEntity();

		allInstitutions = institutionService.findAll();
		if (allInstitutions == null)
			allInstitutions = new ArrayList<>();

		reloadDisplayItems();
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

	private void reloadDisplayItems()
	{
		displayItems = subprogramUnitService.findBySubprogramId(subprogramId);
		if (displayItems == null)
			displayItems = new ArrayList<>();

		List<String> selectedIds = new ArrayList<>();
		for (SubprogramUnitEntity u : displayItems)
		{
			if (u.getInstitution() != null && u.getInstitution().getId() != null)
				selectedIds.add(String.valueOf(u.getInstitution().getId()));
		}

		selectedInstitutionIds = new ArrayList<>();
		for (String id : selectedIds)
			selectedInstitutionIds.add(Long.valueOf(id));

		List<String> source = new ArrayList<>();
		for (InstitutionEntity inst : allInstitutions)
		{
			if (inst.getId() != null && !selectedIds.contains(String.valueOf(inst.getId())))
				source.add(String.valueOf(inst.getId()));
		}

		pickList = new DualListModel<>(source, new ArrayList<>(selectedIds));
	}

	// Checks -> PickList
	public void onSelectionChange()
	{
		if (selectedInstitutionIds == null)
			selectedInstitutionIds = new ArrayList<>();

		List<String> source = new ArrayList<>();
		for (InstitutionEntity inst : allInstitutions)
		{
			if (inst.getId() != null && !selectedInstitutionIds.contains(inst.getId()))
				source.add(String.valueOf(inst.getId()));
		}
		List<String> target = new ArrayList<>();
		for (Long id : selectedInstitutionIds)
			target.add(String.valueOf(id));

		pickList = new DualListModel<>(source, target);
	}

	// PickList -> Checks
	public void onPickListTransfer(TransferEvent event)
	{
		if (pickList != null && pickList.getTarget() != null)
		{
			selectedInstitutionIds = new ArrayList<>();
			for (String id : pickList.getTarget())
				selectedInstitutionIds.add(Long.valueOf(id));
		}
	}

	public boolean isSelected(Long institutionId)
	{
		return selectedInstitutionIds != null && institutionId != null && selectedInstitutionIds.contains(institutionId);
	}

	// Rótulo com CÓDIGO: "MTA01 - Nome da Instituição"
	public String getInstitutionLabel(Long institutionId)
	{
		if (institutionId == null)
			return "—";
		for (InstitutionEntity inst : allInstitutions)
		{
			if (institutionId.equals(inst.getId()))
			{
				String code = inst.getCode();
				String name = inst.getName();
				if (code != null && !code.isBlank() && name != null && !name.isBlank())
					return code + " - " + name;
				if (name != null && !name.isBlank())
					return name;
				if (code != null && !code.isBlank())
					return code;
				return String.valueOf(inst.getId());
			}
		}
		InstitutionEntity inst = institutionService.findById(institutionId).orElse(null);
		if (inst != null && inst.getName() != null)
		{
			if (inst.getCode() != null && !inst.getCode().isBlank())
				return inst.getCode() + " - " + inst.getName();
			return inst.getName();
		}
		return String.valueOf(institutionId);
	}

	// Overload para a PickList (String, sem converter)
	public String getInstitutionLabel(String institutionId)
	{
		if (institutionId == null || institutionId.isBlank())
			return "—";
		return getInstitutionLabel(Long.valueOf(institutionId));
	}

	public String formatDate(LocalDate date)
	{
		return date == null ? "—" : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	// ---- CARDS A CONTAR — directo da PickList ----
	public int getTotalInstitutions()
	{
		return allInstitutions == null ? 0 : allInstitutions.size();
	}

	public int getAddedCount()
	{
		if (pickList != null && pickList.getTarget() != null)
			return pickList.getTarget().size();
		return selectedInstitutionIds == null ? 0 : selectedInstitutionIds.size();
	}

	public int getAvailableCount()
	{
		if (pickList != null && pickList.getSource() != null)
			return pickList.getSource().size();
		return getTotalInstitutions() - getAddedCount();
	}

	public long getTotalCount()
	{
		return displayItems == null ? 0 : displayItems.size();
	}

	public long getActiveCount()
	{
		if (displayItems == null)
			return 0;
		return displayItems.stream().filter(u -> "ACTIVE".equals(u.getStatus())).count();
	}

	public long getInactiveCount()
	{
		return getTotalCount() - getActiveCount();
	}

	public void toggleStatus(SubprogramUnitEntity row)
	{
		if (row == null)
			return;
		row.setStatus("ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE");
		subprogramUnitService.save(row);
		reloadDisplayItems();
	}

	public void delete(SubprogramUnitEntity row)
	{
		if (row == null || row.getId() == null)
			return;
		subprogramUnitService.delete(row.getId());
		reloadDisplayItems();
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Instituição removida."));
	}

	// Vai para a página de confirmação SEM gravar
	public String goToConfirm()
	{
		if (subprogramId == null || subprogram == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Subprograma não seleccionado."));
			return null;
		}

		List<Long> target = selectedInstitutionIds != null ? selectedInstitutionIds : new ArrayList<>();

		List<SubprogramUnitEntity> preview = new ArrayList<>();
		for (Long institutionId : target)
		{
			SubprogramUnitEntity existing = null;
			for (SubprogramUnitEntity u : displayItems)
			{
				if (u.getInstitution() != null && institutionId.equals(u.getInstitution().getId()))
				{
					existing = u;
					break;
				}
			}

			if (existing != null)
			{
				preview.add(existing);
				continue;
			}

			InstitutionEntity inst = institutionService.findById(institutionId).orElse(null);
			if (inst == null)
				continue;

			SubprogramUnitEntity entity = new SubprogramUnitEntity();
			entity.setSubprogram(subprogram);
			entity.setInstitution(inst);
			entity.setYear(OffsetDateTime.now().getYear());
			entity.setStatus("ACTIVE");
			entity.setCreatedAt(OffsetDateTime.now());
			preview.add(entity);
		}

		displayItems = preview;
		return "/pages/planning/subprogram-units-confirm?faces-redirect=true&subprogramId=" + subprogramId;
	}

	// Volta da confirm para a pickList SEM gravar
	public String goBackToUnits()
	{
		reloadDisplayItems();
		return "/pages/planning/subprogram-unit?faces-redirect=true&subprogramId=" + subprogramId;
	}

	// Grava de verdade o que foi confirmado
	public String confirm()
	{
		if (subprogramId == null || subprogram == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Subprograma não seleccionado."));
			return null;
		}

		List<Long> target = selectedInstitutionIds != null ? selectedInstitutionIds : new ArrayList<>();

		List<SubprogramUnitEntity> saved = subprogramUnitService.findBySubprogramId(subprogramId);
		if (saved == null)
			saved = new ArrayList<>();

		for (SubprogramUnitEntity old : new ArrayList<>(saved))
		{
			Long oldId = old.getInstitution() != null ? old.getInstitution().getId() : null;
			if (oldId == null || !target.contains(oldId))
				subprogramUnitService.delete(old.getId());
		}

		for (Long institutionId : target)
		{
			boolean jaExiste = saved.stream().anyMatch(u -> u.getInstitution() != null && institutionId.equals(u.getInstitution().getId()));
			if (jaExiste)
				continue;

			InstitutionEntity inst = institutionService.findById(institutionId).orElse(null);
			if (inst == null)
				continue;

			SubprogramUnitEntity entity = new SubprogramUnitEntity();
			entity.setSubprogram(subprogram);
			entity.setInstitution(inst);
			entity.setYear(OffsetDateTime.now().getYear());
			entity.setStatus("ACTIVE");
			entity.setCreatedAt(OffsetDateTime.now());
			entity.setCreatedById(getCurrentUserId());
			subprogramUnitService.save(entity);
		}

		reloadDisplayItems();
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Unidades associadas ao subprograma com sucesso."));
		return "/pages/planning/subprograms?faces-redirect=true";
	}

	public String goBack()
	{
		subprogramId = null;
		subprogram = null;
		displayItems = new ArrayList<>();
		selectedInstitutionIds = new ArrayList<>();
		pickList = new DualListModel<>(new ArrayList<>(), new ArrayList<>());
		return "/pages/planning/subprograms?faces-redirect=true";
	}

	public Long getSubprogramId()
	{
		return subprogramId;
	}

	public void setSubprogramId(Long subprogramId)
	{
		this.subprogramId = subprogramId;
	}

	public SubprogramEntity getSubprogram()
	{
		return subprogram;
	}

	public void setSubprogram(SubprogramEntity subprogram)
	{
		this.subprogram = subprogram;
	}

	public List<InstitutionEntity> getAllInstitutions()
	{
		return allInstitutions;
	}

	public void setAllInstitutions(List<InstitutionEntity> allInstitutions)
	{
		this.allInstitutions = allInstitutions;
	}

	public List<Long> getSelectedInstitutionIds()
	{
		return selectedInstitutionIds;
	}

	public void setSelectedInstitutionIds(List<Long> selectedInstitutionIds)
	{
		this.selectedInstitutionIds = selectedInstitutionIds;
	}

	public List<SubprogramUnitEntity> getDisplayItems()
	{
		return displayItems;
	}

	// Página de confirmar — NÃO recarrega, senão apagava o preview
	public void initConfirm()
	{
		if (subprogramId == null)
			return;
		if (subprogram == null)
			subprogram = subprogramService.findById(subprogramId);
		if (allInstitutions == null || allInstitutions.isEmpty())
			allInstitutions = institutionService.findAll();
		// Não chama reloadDisplayItems() aqui de propósito
	}
	
 

	public void setDisplayItems(List<SubprogramUnitEntity> displayItems)
	{
		this.displayItems = displayItems;
	}

	public DualListModel<String> getPickList()
	{
		return pickList;
	}

	public void setPickList(DualListModel<String> pickList)
	{
		this.pickList = pickList;
	}
}