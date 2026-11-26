package mz.co.biodiversity.controller.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.service.IMeasureUnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.io.Serializable;
import java.util.List;

@Component("measureUnitBean")
@Scope("session")
public class MeasureUnitBean implements Serializable
{

	@Autowired
	private IMeasureUnitService service;

	private List<MeasureUnitEntity> items;
	private List<MeasureUnitEntity> filteredItems;
	private MeasureUnitEntity selected = new MeasureUnitEntity();
	private Long id;

	public List<MeasureUnitEntity> getItems()
	{
		if (items == null)
			items = service.findAll();
		return items;
	}

	public long getTotal()
	{
		return getItems().size();
	}

	public long getTotalActive()
	{
		return getItems().stream().filter(m -> Boolean.TRUE.equals(m.getActive())).count();
	}

	public long getTotalInactive()
	{
		return getItems().stream().filter(m -> !Boolean.TRUE.equals(m.getActive())).count();
	}

	public void prepareNew()
	{
		selected = new MeasureUnitEntity();
		selected.setActive(true);
		selected.setYear(2026);
	}

	public void prepareEdit(MeasureUnitEntity m)
	{
		selected = m;
	}

	public void load()
	{
		if (id != null)
		{
			MeasureUnitEntity found = service.findById(id);
			if (found != null)
				selected = found;
		}
	}

	public String save()
	{
		try
		{
			service.save(selected);
			items = null;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Unidade de medida guardada com sucesso."));
			return "/pages/administration/measure-unit?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
			return null;
		}
	}

	public void delete(MeasureUnitEntity m)
	{
		service.deleteById(m.getId());
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Removido", "Unidade de medida removida."));
	}

	public List<MeasureUnitEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<MeasureUnitEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public MeasureUnitEntity getSelected()
	{
		return selected;
	}

	public void setSelected(MeasureUnitEntity selected)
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