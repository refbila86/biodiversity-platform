package mz.co.biodiversity.controller.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.model.entity.ResultIndicatorEntity;
import mz.co.biodiversity.service.IMeasureUnitService;
import mz.co.biodiversity.service.IResultIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.io.Serializable;
import java.time.Year;
import java.util.List;

@Component("resultIndicatorBean")
@Scope("session")
public class ResultIndicatorBean implements Serializable
{

	@Autowired
	private IResultIndicatorService service;

	@Autowired
	private IMeasureUnitService measureUnitService;

	private List<ResultIndicatorEntity> items;
	private List<ResultIndicatorEntity> filteredItems;
	private List<MeasureUnitEntity> measureUnits;
	private ResultIndicatorEntity selected = new ResultIndicatorEntity();
	private Long id;

	public int getCurrentYear()
	{
		return Year.now().getValue();
	}

	public List<ResultIndicatorEntity> getItems()
	{
		if (items == null)
			items = service.findAll();
		return items;
	}

	// ESTE MÉTODO É QUE TRAZ AS UNIDADES PARA O COMBO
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
		selected = new ResultIndicatorEntity();
		selected.setActive(true);
		selected.setYear(getCurrentYear());
		reloadMeasureUnits();
	}

	public void prepareEdit(ResultIndicatorEntity r)
	{
		selected = r;
		selected.setYear(getCurrentYear());
		reloadMeasureUnits();
	}

	public void load()
	{
		if (id != null)
		{
			ResultIndicatorEntity found = service.findById(id);
			if (found != null)
				selected = found;
		}
	}

	public String save()
	{
		try
		{
			// ANO SEMPRE FIXO, MESMO QUE ALGUÉM TENTE MUDAR
			selected.setYear(getCurrentYear());
			if (selected.getActive() == null)
				selected.setActive(true);
			service.save(selected);
			items = null;
			measureUnits = null;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Indicador de Resultado guardado com sucesso."));
			return "/pages/indicators/result-indicator?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
			return null;
		}
	}

	public void delete(ResultIndicatorEntity r)
	{
		service.deleteById(r.getId());
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Removido", "Indicador de Resultado removido."));
	}

	public List<ResultIndicatorEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<ResultIndicatorEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public ResultIndicatorEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ResultIndicatorEntity selected)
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