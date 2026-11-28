package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.service.IStrategicInstrumentService;

@Component("strategicInstrumentBean")
@Scope("view")
public class StrategicInstrumentBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	private final IStrategicInstrumentService service;

	private StrategicInstrumentEntity selected = new StrategicInstrumentEntity();
	private Long id;
	private List<StrategicInstrumentEntity> items;

	public StrategicInstrumentBean(IStrategicInstrumentService service)
	{
		this.service = service;
	}

	public List<StrategicInstrumentEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	public long getTotalCount()
	{
		return getItems().size();
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(i -> Boolean.TRUE.equals(i.getActive())).count();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	public void load()
	{
		if (id != null)
		{
			selected = getItems().stream().filter(i -> id.equals(i.getId())).findFirst().orElse(new StrategicInstrumentEntity());
		} else
		{
			selected = new StrategicInstrumentEntity();
		}
	}

	public String prepareNew()
	{
		return "/pages/strategy/strategic-instrument-include?faces-redirect=true";
	}

	public String prepareEdit(StrategicInstrumentEntity item)
	{
		return "/pages/strategy/strategic-instrument-include?faces-redirect=true&id=" + item.getId();
	}

	public String save()
	{
		selected = service.save(selected);
		items = null;
		return "/pages/strategy/strategic-instruments?faces-redirect=true";
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
	}

	public StrategicInstrumentEntity getSelected()
	{
		return selected;
	}

	public void setSelected(StrategicInstrumentEntity selected)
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