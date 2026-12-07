package mz.co.biodiversity.controller.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.util.List;
import mz.co.biodiversity.model.entity.FiscalYearEntity;
import mz.co.biodiversity.service.IFiscalYearService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("session")
public class FiscalYearBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private IFiscalYearService service;

	private List<FiscalYearEntity> items;
	private FiscalYearEntity selected;
	private long totalCount;
	private long activeCount;
	private long inactiveCount;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = service.findAllOrdered();
		totalCount = items.size();
		activeCount = items.stream().filter(i -> Boolean.TRUE.equals(i.getActive())).count();
		inactiveCount = totalCount - activeCount;
		if (selected == null)
		{
			selected = new FiscalYearEntity();
		}
	}

	public void prepareNew()
	{
		selected = new FiscalYearEntity();
		selected.setActive(Boolean.TRUE);
	}

	public void prepareEdit(FiscalYearEntity entity)
	{
		selected = entity;
	}

	public void save()
	{
		service.save(selected);
		load();
		addMessage("Ano fiscal gravado com sucesso.");
	}

	public void toggleActive(FiscalYearEntity entity)
	{
		entity.setActive(!Boolean.TRUE.equals(entity.getActive()));
		service.save(entity);
		load();
	}

	public void delete(Long id)
	{
		service.delete(id);
		load();
		addMessage("Ano fiscal removido com sucesso.");
	}

	private void addMessage(String message)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
	}

	public List<FiscalYearEntity> getItems()
	{
		return items;
	}

	public void setItems(List<FiscalYearEntity> items)
	{
		this.items = items;
	}

	public FiscalYearEntity getSelected()
	{
		return selected;
	}

	public void setSelected(FiscalYearEntity selected)
	{
		this.selected = selected;
	}

	public long getTotalCount()
	{
		return totalCount;
	}

	public long getActiveCount()
	{
		return activeCount;
	}

	public long getInactiveCount()
	{
		return inactiveCount;
	}
}