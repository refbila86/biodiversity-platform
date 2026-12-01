package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.primefaces.model.DualListModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.ISubprogramService;
import mz.co.biodiversity.service.ISubprogramUnitService;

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

	private Long subprogramId;
	private SubprogramEntity subprogram;
	private List<InstitutionEntity> allInstitutions = new ArrayList<>();
	private List<SubprogramUnitEntity> displayItems = new ArrayList<>();

	// Esquerda = disponíveis | Direita = seleccionadas (ids, para não precisar de
	// converter)
	private DualListModel<Long> pickList = new DualListModel<>(new ArrayList<>(), new ArrayList<>());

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

	private void reloadDisplayItems()
	{
		displayItems = subprogramUnitService.findBySubprogramId(subprogramId);
		if (displayItems == null)
			displayItems = new ArrayList<>();

		List<Long> selectedIds = new ArrayList<>();
		for (SubprogramUnitEntity u : displayItems)
		{
			if (u.getInstitution() != null && u.getInstitution().getId() != null)
				selectedIds.add(u.getInstitution().getId());
		}

		List<Long> source = new ArrayList<>();
		for (InstitutionEntity inst : allInstitutions)
		{
			if (inst.getId() != null && !selectedIds.contains(inst.getId()))
				source.add(inst.getId());
		}

		pickList = new DualListModel<>(source, new ArrayList<>(selectedIds));
	}

	public String getInstitutionLabel(Long institutionId)
	{
		if (institutionId == null)
			return "—";
		for (InstitutionEntity inst : allInstitutions)
		{
			if (institutionId.equals(inst.getId()))
			{
				if (inst.getName() != null && !inst.getName().isBlank())
					return inst.getName();
				if (inst.getCode() != null)
					return inst.getCode();
				return String.valueOf(inst.getId());
			}
		}
		// Se a instituição já estava gravada mas não veio em findAll(), vai buscar
		InstitutionEntity inst = institutionService.findById(institutionId).orElse(null);
		if (inst != null && inst.getName() != null)
			return inst.getName();
		return String.valueOf(institutionId);
	}

	public String formatDate(LocalDate date)
	{
		return date == null ? "—" : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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
	// Só monta o preview a partir do que está do lado direito do pickList
	public String goToConfirm()
	{
		if (subprogramId == null || subprogram == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Subprograma não seleccionado."));
			return null;
		}

		List<Long> target = pickList.getTarget() != null ? pickList.getTarget() : new ArrayList<>();

		List<SubprogramUnitEntity> preview = new ArrayList<>();
		for (Long institutionId : target)
		{
			// Reaproveita a já gravada, se existir, para manter id / status / ano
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
		return "/pages/planning/subprogram-unit-confirm?faces-redirect=true&subprogramId=" + subprogramId;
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

		List<Long> target = pickList.getTarget() != null ? pickList.getTarget() : new ArrayList<>();

		// Busca o estado real gravado para comparar, não o preview
		List<SubprogramUnitEntity> saved = subprogramUnitService.findBySubprogramId(subprogramId);
		if (saved == null)
			saved = new ArrayList<>();

		// Remove as que saíram do lado direito
		for (SubprogramUnitEntity old : new ArrayList<>(saved))
		{
			Long oldId = old.getInstitution() != null ? old.getInstitution().getId() : null;
			if (oldId == null || !target.contains(oldId))
				subprogramUnitService.delete(old.getId());
		}

		// Grava as novas que entraram do lado direito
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

	public List<SubprogramUnitEntity> getDisplayItems()
	{
		return displayItems;
	}

	public void setDisplayItems(List<SubprogramUnitEntity> displayItems)
	{
		this.displayItems = displayItems;
	}

	public DualListModel<Long> getPickList()
	{
		return pickList;
	}

	public void setPickList(DualListModel<Long> pickList)
	{
		this.pickList = pickList;
	}
}