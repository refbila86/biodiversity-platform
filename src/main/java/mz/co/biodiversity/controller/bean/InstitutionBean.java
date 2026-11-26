package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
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

	private final IInstitutionService service;
	private final IMainUnitService mainUnitService;

	private InstitutionEntity selected = new InstitutionEntity();
	private Long id;
	private List<InstitutionEntity> items;
	private List<InstitutionEntity> filteredItems;
	private List<MainUnitEntity> mainUnits;

	public InstitutionBean(IInstitutionService service, IMainUnitService mainUnitService)
	{
		this.service = service;
		this.mainUnitService = mainUnitService;
	}

	@PostConstruct
	public void init()
	{
		// TRAZ A LISTA DAS 25 UNIDADES MÃE
		this.mainUnits = mainUnitService.findAllActive();
	}

	// ---- LISTA DE UNIDADES MÃE PARA A COMBOBOX ----
	public List<MainUnitEntity> getMainUnits()
	{
		if (mainUnits == null)
		{
			mainUnits = mainUnitService.findAllActive();
		}
		return mainUnits;
	}

	public List<InstitutionEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll(); // já vem com LEFT JOIN FETCH mainUnit
		}
		return items;
	}

	public void onPublicEntityChange()
	{
		// Não = limpa a Unidade Central
		if (!Boolean.TRUE.equals(selected.getPublic_entity()))
		{
			selected.setMainUnit(null);
		}
	}

	public String save()
	{
		// Se é pública, a Unidade Central é obrigatória
		if (Boolean.TRUE.equals(selected.getPublic_entity()) && selected.getMainUnit() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a unidade central."));
			return null;
		}
		// Se NÃO é pública, limpa
		if (!Boolean.TRUE.equals(selected.getPublic_entity()))
		{
			selected.setMainUnit(null);
		}

		selected = service.save(selected);
		items = null;
		filteredItems = null;
		return "/pages/administration/institutions?faces-redirect=true";
	}

	public List<InstitutionEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<InstitutionEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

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

	// Filtro por Unidade Mãe na lista
	public List<String> getMainUnitNames()
	{
		return getItems().stream().map(i -> i.getMainUnit() != null ? i.getMainUnit().getDescription() : null).filter(Objects::nonNull).distinct().sorted()
				.collect(Collectors.toList());
	}

	public void load()
	{
		if (id != null)
		{
			selected = service.findById(id).orElse(new InstitutionEntity());
		} else
		{
			selected = new InstitutionEntity();
		}
		if (mainUnits == null)
		{
			mainUnits = mainUnitService.findAllActive();
		}
	}

	public String prepareNew()
	{
		return "/pages/administration/institutions-include?faces-redirect=true";
	}

	public String prepareEdit(InstitutionEntity item)
	{
		return "/pages/administration/institutions-include?faces-redirect=true&id=" + item.getId();
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
		filteredItems = null;
	}
}