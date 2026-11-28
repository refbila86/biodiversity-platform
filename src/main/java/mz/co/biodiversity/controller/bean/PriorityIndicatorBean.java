package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.model.entity.PriorityIndicatorEntity;
import mz.co.biodiversity.model.enums.DimensionEnum;
import mz.co.biodiversity.service.IMeasureUnitService;
import mz.co.biodiversity.service.IPriorityIndicatorService;

@Component("priorityIndicatorBean")
@Scope("view")
public class PriorityIndicatorBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	private final IPriorityIndicatorService service;
	private final IMeasureUnitService measureUnitService;

	private PriorityIndicatorEntity selected = new PriorityIndicatorEntity();
	private List<PriorityIndicatorEntity> items;
	private List<MeasureUnitEntity> measureUnits;

	public PriorityIndicatorBean(IPriorityIndicatorService service, IMeasureUnitService measureUnitService)
	{
		this.service = service;
		this.measureUnitService = measureUnitService;
	}

	public List<PriorityIndicatorEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	// Acrescenta estes 2 métodos + esta classe interna no fim do Bean

	public List<DimensionGroup> getGroups()
	{
		List<DimensionGroup> groups = new ArrayList<>();
		for (DimensionEnum dimension : DimensionEnum.values())
		{
			List<PriorityIndicatorEntity> list = getItems().stream().filter(i -> dimension.equals(i.getDimension())).toList();
			if (!list.isEmpty())
			{
				groups.add(new DimensionGroup(dimension, list));
			}
		}
		return groups;
	}

	public static class DimensionGroup implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private DimensionEnum dimension;
		private List<PriorityIndicatorEntity> items;

		public DimensionGroup(DimensionEnum dimension, List<PriorityIndicatorEntity> items)
		{
			this.dimension = dimension;
			this.items = items;
		}

		public DimensionEnum getDimension()
		{
			return dimension;
		}

		public void setDimension(DimensionEnum dimension)
		{
			this.dimension = dimension;
		}

		public List<PriorityIndicatorEntity> getItems()
		{
			return items;
		}

		public void setItems(List<PriorityIndicatorEntity> items)
		{
			this.items = items;
		}
	}

	public List<MeasureUnitEntity> getMeasureUnits()
	{
		if (measureUnits == null)
		{
			measureUnits = measureUnitService.findAll();
		}
		return measureUnits;
	}

	public DimensionEnum[] getDimensions()
	{
		return DimensionEnum.values();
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
		selected = new PriorityIndicatorEntity();
		selected.setActive(true);
		selected.setYear(Year.now().getValue());
	}

	public void prepareEdit(PriorityIndicatorEntity item)
	{
		selected = item;
		if (selected.getYear() == null)
		{
			selected.setYear(Year.now().getValue());
		}
	}

	public void save()
	{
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

	public PriorityIndicatorEntity getSelected()
	{
		return selected;
	}

	public void setSelected(PriorityIndicatorEntity selected)
	{
		this.selected = selected;
	}
}