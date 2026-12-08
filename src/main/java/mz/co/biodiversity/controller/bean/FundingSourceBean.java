package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.FundingSourceEntity;
import mz.co.biodiversity.model.enums.FundingSourceTypeEnum;
import mz.co.biodiversity.service.IFundingSourceService;

@Component
@Scope("session")
public class FundingSourceBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private IFundingSourceService service;

	private List<FundingSourceEntity> items = new ArrayList<>();
	private FundingSourceEntity selected = new FundingSourceEntity();

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = service.findAll();
	}

	public FundingSourceTypeEnum[] getTypes()
	{
		return FundingSourceTypeEnum.values();
	}

	public void prepareNew()
	{
		selected = new FundingSourceEntity();
		selected.setActive(true);
	}

	public void prepareEdit(FundingSourceEntity row)
	{
		selected = row;
	}

	public void save()
	{
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva o código."));
			return;
		}
		if (selected.getDescription() == null || selected.getDescription().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Escreva a descrição."));
			return;
		}

		selected.setCode(selected.getCode().trim().toUpperCase());

		List<FundingSourceEntity> byCode = service.findByCode(selected.getCode());
		for (FundingSourceEntity other : byCode)
		{
			if (selected.getId() == null || !other.getId().equals(selected.getId()))
			{
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Código já existe."));
				return;
			}
		}

		if (selected.getActive() == null)
		{
			selected.setActive(true);
		}

		service.save(selected);
		load();
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Fonte de Financiamento gravada com sucesso."));
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		load();
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Fonte de Financiamento eliminada."));
	}

	public void toggleStatus(FundingSourceEntity row)
	{
		row.setActive(!Boolean.TRUE.equals(row.getActive()));
		service.save(row);
		load();
	}

	public int getTotalCount()
	{
		return items == null ? 0 : items.size();
	}

	public int getActiveCount()
	{
		if (items == null)
			return 0;
		int count = 0;
		for (FundingSourceEntity item : items)
		{
			if (Boolean.TRUE.equals(item.getActive()))
				count++;
		}
		return count;
	}

	public int getInactiveCount()
	{
		return getTotalCount() - getActiveCount();
	}

	public List<FundingSourceEntity> getItems()
	{
		if (items == null || items.isEmpty())
		{
			load();
		}
		return items;
	}

	public void setItems(List<FundingSourceEntity> items)
	{
		this.items = items;
	}

	public FundingSourceEntity getSelected()
	{
		return selected;
	}

	public void setSelected(FundingSourceEntity selected)
	{
		this.selected = selected;
	}
}