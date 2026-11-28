package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.Year;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.BiodiversityIndicatorEntity;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.service.IBiodiversityIndicatorService;
import mz.co.biodiversity.service.IMeasureUnitService;

@Component("biodiversityIndicatorBean")
@Scope("view")
public class BiodiversityIndicatorBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	private final IBiodiversityIndicatorService service;
	private final IMeasureUnitService measureUnitService;

	private BiodiversityIndicatorEntity selected = new BiodiversityIndicatorEntity();
	private List<BiodiversityIndicatorEntity> items;
	private List<MeasureUnitEntity> measureUnits;

	public BiodiversityIndicatorBean(IBiodiversityIndicatorService service, IMeasureUnitService measureUnitService)
	{
		this.service = service;
		this.measureUnitService = measureUnitService;
	}

	public List<BiodiversityIndicatorEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	public List<MeasureUnitEntity> getMeasureUnits()
	{
		if (measureUnits == null)
		{
			measureUnits = measureUnitService.findAll();
		}
		return measureUnits;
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

	public void prepareNew()
	{
		selected = new BiodiversityIndicatorEntity();
		selected.setActive(true);
		selected.setYear(Year.now().getValue());
	}

	public void prepareEdit(BiodiversityIndicatorEntity item)
	{
		selected = item;
		if (selected.getYear() == null)
		{
			selected.setYear(Year.now().getValue());
		}
	}

	public void save()
	{
		// Garante que o ano nunca fica vazio
		if (selected.getYear() == null)
		{
			selected.setYear(Year.now().getValue());
		}
		selected = service.save(selected);
		items = null;
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
	}

	public BiodiversityIndicatorEntity getSelected()
	{
		return selected;
	}

	public void setSelected(BiodiversityIndicatorEntity selected)
	{
		this.selected = selected;
	}
}