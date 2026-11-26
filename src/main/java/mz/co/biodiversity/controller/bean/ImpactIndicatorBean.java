package mz.co.biodiversity.controller.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.service.IImpactIndicatorService;
import mz.co.biodiversity.service.IMeasureUnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.io.Serializable;
import java.time.Year;
import java.util.List;

@Component("impactIndicatorBean")
@Scope("session")
public class ImpactIndicatorBean implements Serializable
{

	@Autowired
	private IImpactIndicatorService service;

	@Autowired
	private IMeasureUnitService measureUnitService;

	private List<ImpactIndicatorEntity> items;
	private List<ImpactIndicatorEntity> filteredItems;
	private List<MeasureUnitEntity> measureUnits;
	private ImpactIndicatorEntity selected = new ImpactIndicatorEntity();
	private Long id;

	public int getCurrentYear()
	{
		return Year.now().getValue();
	}

	public List<ImpactIndicatorEntity> getItems()
	{
		if (items == null)
			items = service.findAll();
		return items;
	}

	public List<MeasureUnitEntity> getMeasureUnits()
	{
		if (measureUnits == null)
			measureUnits = measureUnitService.findAll();
		return measureUnits;
	}

	public void reloadMeasureUnits()
	{
		measureUnits = measureUnitService.findAll();
	}

	public long getTotal()
	{
		return getItems().size();
	}

	public long getTotalActive()
	{
		return getItems().stream().filter(i -> Boolean.TRUE.equals(i.getActive())).count();
	}

	public long getTotalInactive()
	{
		return getItems().stream().filter(i -> !Boolean.TRUE.equals(i.getActive())).count();
	}

	public void prepareNew()
	{
		selected = new ImpactIndicatorEntity();
		selected.setActive(true);
		selected.setYear(getCurrentYear());
		reloadMeasureUnits();
	}

	public void prepareEdit(ImpactIndicatorEntity i)
	{
		selected = i;
		selected.setYear(getCurrentYear());
		reloadMeasureUnits();
	}

	public void load()
	{
		if (id != null)
		{
			ImpactIndicatorEntity found = service.findById(id);
			if (found != null)
				selected = found;
		}
	}

	public String save()
	{
		try
		{
			selected.setYear(getCurrentYear());
			if (selected.getActive() == null)
				selected.setActive(true);
			service.save(selected);
			items = null;
			measureUnits = null;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Indicador de Impacto guardado com sucesso."));
			return "/pages/indicators/impact-indicator?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
			return null;
		}
	}

	public void delete(ImpactIndicatorEntity i)
	{
		service.deleteById(i.getId());
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Removido", "Indicador de Impacto removido."));
	}

	public List<ImpactIndicatorEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<ImpactIndicatorEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public ImpactIndicatorEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ImpactIndicatorEntity selected)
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
}