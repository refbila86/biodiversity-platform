package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.MainUnitEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IMainUnitService;

@Component("institutionBean")
@Scope("view")
public class InstitutionBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IInstitutionService institutionService;
	private final IMainUnitService mainUnitService;

	private InstitutionEntity selected = new InstitutionEntity();
	private Long id;
	private List<InstitutionEntity> items;
	private List<InstitutionEntity> filteredItems;
	private List<MainUnitEntity> mainUnits;

	// CORRIGIDO: Long em vez de objectos — sem converter
	private Long selectedMainUnitId;
	private Long selectedAssociatedInstitutionId;
	private List<InstitutionEntity> associatedInstitutions = new ArrayList<>();

	public InstitutionBean(IInstitutionService institutionService, IMainUnitService mainUnitService)
	{
		this.institutionService = institutionService;
		this.mainUnitService = mainUnitService;
	}

	@PostConstruct
	public void init()
	{
		this.mainUnits = mainUnitService.findAllActive();
	}

	// ---- UNIDADES CENTRAIS ----
	public List<MainUnitEntity> getMainUnits()
	{
		if (mainUnits == null)
		{
			mainUnits = mainUnitService.findAllActive();
		}
		return mainUnits;
	}

	// ---- INSTITUIÇÕES ASSOCIADAS ----
	public List<InstitutionEntity> getAssociatedInstitutions()
	{
		return associatedInstitutions;
	}

	private void loadAssociated()
	{
		associatedInstitutions = new ArrayList<>();
		if (Boolean.TRUE.equals(selected.getPublic_entity()) && selected.getMainUnit() != null)
		{
			Long muId = selected.getMainUnit().getId();
			for (InstitutionEntity i : institutionService.findByMainUnitId(muId))
			{
				if (selected.getId() == null || !selected.getId().equals(i.getId()))
				{
					associatedInstitutions.add(i);
				}
			}
		}
	}

	public void onAssociatedInstitutionsChange()
	{
		if (selectedAssociatedInstitutionId == null)
		{
			selected.setAcronym(null);
			return;
		}

		InstitutionEntity fresh = institutionService.findById(selectedAssociatedInstitutionId).orElse(null);
		if (fresh == null)
		{
			selected.setAcronym(null);
			return;
		}

		MainUnitEntity mainUnit = fresh.getMainUnit();
		if (mainUnit == null || mainUnit.getCode() == null)
		{
			selected.setAcronym(null);
			return;
		}

		String mainUnitCode = mainUnit.getCode().trim();
		if (mainUnitCode.isEmpty())
		{
			selected.setAcronym(null);
			return;
		}

		String sectorAcronym = null;
		if (mainUnit.getSector() != null)
			sectorAcronym = mainUnit.getSector().getAcronym();

		if (mainUnitCode.length() == 9 && sectorAcronym != null && !sectorAcronym.trim().isEmpty())
		{
			selected.setAcronym(sectorAcronym.trim().toUpperCase());
		} else
		{
			selected.setAcronym(null);
		}
	}

	public void onPublicEntityChange()
	{
		selectedAssociatedInstitutionId = null;
		selectedMainUnitId = null;
		if (!Boolean.TRUE.equals(selected.getPublic_entity()))
		{
			selected.setMainUnit(null);
		}
		loadAssociated();
	}

	public void onMainUnitChange()
	{
		selectedAssociatedInstitutionId = null;

		// Resolve o Long para o objecto MainUnitEntity
		if (selectedMainUnitId == null)
		{
			selected.setMainUnit(null);
			selected.setAcronym(null);
			loadAssociated();
			return;
		}

		MainUnitEntity fresh = mainUnitService.findById(selectedMainUnitId).orElse(null);
		if (fresh == null)
		{
			selected.setMainUnit(null);
			selected.setAcronym(null);
			loadAssociated();
			return;
		}

		selected.setMainUnit(fresh);
		loadAssociated();

		// Sigla vem do sector da Unidade Central: main_unit.sector_id -> sector.acronym
		if (selected.getMainUnit().getSector() != null && selected.getMainUnit().getSector().getAcronym() != null
				&& !selected.getMainUnit().getSector().getAcronym().trim().isEmpty())
		{
			selected.setAcronym(selected.getMainUnit().getSector().getAcronym().trim().toUpperCase());
		} else
		{
			selected.setAcronym(null);
		}
	}

	public void onAssociatedInstitutionChange()
	{
		// A sigla já veio da Unidade Central (onMainUnitChange).
		// Só limpa se não houver associada nem central.
		if (selectedAssociatedInstitutionId == null && (selected == null || selected.getMainUnit() == null))
		{
			selected.setAcronym(null);
		}
	}

	// ---- LISTA ----
	public List<InstitutionEntity> getItems()
	{
		if (items == null)
		{
			items = institutionService.findAll();
		}
		return items;
	}

	public List<InstitutionEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<InstitutionEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public boolean isActive(InstitutionEntity item)
	{
		String s = item.getStatus();
		return s != null && (s.equalsIgnoreCase("ACTIVE") || s.equalsIgnoreCase("ACTIVO"));
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(this::isActive).count();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	public List<String> getLevels()
	{
		return getItems().stream().map(InstitutionEntity::getAdministrative_level).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
	}

	public List<String> getStatuses()
	{
		return getItems().stream().map(InstitutionEntity::getStatus).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
	}

	public List<String> getMainUnitNames()
	{
		return getItems().stream().map(i -> i.getMainUnit() != null ? i.getMainUnit().getDescription() : null).filter(Objects::nonNull).distinct().sorted()
				.collect(Collectors.toList());
	}

	// ---- CICLO DE VIDA / NAVEGAÇÃO ----
	public void load()
	{
		if (id != null)
		{
			selected = institutionService.findById(id).orElse(new InstitutionEntity());
		} else
		{
			selected = new InstitutionEntity();
		}
		// Sincroniza o Long com o objecto carregado (para o editar funcionar)
		selectedMainUnitId = selected.getMainUnit() != null ? selected.getMainUnit().getId() : null;
		selectedAssociatedInstitutionId = null;
		if (mainUnits == null)
		{
			mainUnits = mainUnitService.findAllActive();
		}
		loadAssociated();
	}

	public String prepareNew()
	{
		return "/pages/administration/institutions-include?faces-redirect=true";
	}

	public String prepareEdit(InstitutionEntity item)
	{
		return "/pages/administration/institutions-include?faces-redirect=true&id=" + item.getId();
	}

	public String save()
	{
		if (Boolean.TRUE.equals(selected.getPublic_entity()) && selectedMainUnitId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a unidade central."));
			return null;
		}

		// Resolve o Long para o objecto antes de gravar
		if (Boolean.TRUE.equals(selected.getPublic_entity()) && selectedMainUnitId != null)
		{
			MainUnitEntity mu = mainUnitService.findById(selectedMainUnitId).orElse(null);
			selected.setMainUnit(mu);
		} else
		{
			selected.setMainUnit(null);
		}

		selected = institutionService.save(selected);
		items = null;
		filteredItems = null;
		selectedAssociatedInstitutionId = null;
		selectedMainUnitId = null;
		return "/pages/administration/institutions?faces-redirect=true";
	}

	public void delete(Long id)
	{
		institutionService.deleteById(id);
		items = null;
		filteredItems = null;
	}

	// ---- GETTERS / SETTERS ----
	public InstitutionEntity getSelected()
	{
		return selected;
	}

	public void setSelected(InstitutionEntity selected)
	{
		this.selected = selected;
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public Long getSelectedMainUnitId()
	{
		return selectedMainUnitId;
	}

	public void setSelectedMainUnitId(Long selectedMainUnitId)
	{
		this.selectedMainUnitId = selectedMainUnitId;
	}

	public Long getSelectedAssociatedInstitutionId()
	{
		return selectedAssociatedInstitutionId;
	}

	public void setSelectedAssociatedInstitutionId(Long selectedAssociatedInstitutionId)
	{
		this.selectedAssociatedInstitutionId = selectedAssociatedInstitutionId;
	}
}