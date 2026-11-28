package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.FocalPointEntity;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.service.IFocalPointService;
import mz.co.biodiversity.service.IInstitutionService;

@Component("focalPointBean")
@Scope("view")
public class FocalPointBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	private final IFocalPointService service;
	private final IInstitutionService institutionService;

	private FocalPointEntity selected = new FocalPointEntity();
	private Long id;
	private List<FocalPointEntity> items;
	private List<InstitutionEntity> institutions;

	public FocalPointBean(IFocalPointService service, IInstitutionService institutionService)
	{
		this.service = service;
		this.institutionService = institutionService;
	}

	public List<FocalPointEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	public List<InstitutionEntity> getInstitutions()
	{
		if (institutions == null)
		{
			institutions = institutionService.findAll();
		}
		return institutions;
	}

	public String getInstitutionName(Long institutionId)
	{
		if (institutionId == null)
		{
			return "—";
		}
		return getInstitutions().stream().filter(i -> institutionId.equals(i.getId())).map(i -> i.getCode() + " - " + i.getName()).findFirst().orElse("—");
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
			selected = getItems().stream().filter(i -> id.equals(i.getId())).findFirst().orElse(new FocalPointEntity());
		} else
		{
			selected = new FocalPointEntity();
		}
	}

	public String prepareNew()
	{
		return "/pages/administration/focal-points-include?faces-redirect=true";
	}

	public String prepareEdit(FocalPointEntity item)
	{
		return "/pages/administration/focal-points-include?faces-redirect=true&id=" + item.getId();
	}

	public String save()
	{
		selected = service.save(selected);
		items = null;
		return "/pages/administration/focal-points?faces-redirect=true";
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
	}

	public FocalPointEntity getSelected()
	{
		return selected;
	}

	public void setSelected(FocalPointEntity selected)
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