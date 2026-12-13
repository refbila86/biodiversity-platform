package mz.co.biodiversity.controller.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import mz.co.biodiversity.model.entity.CurrencyEntity;
import mz.co.biodiversity.service.ICurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("session")
public class CurrencyBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private ICurrencyService service;

	private List<CurrencyEntity> items;
	private CurrencyEntity selected;
	private long totalCount;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = service.findAllOrdered();
		totalCount = items.size();
		if (selected == null)
		{
			selected = new CurrencyEntity();
		}
	}

	public void prepareNew()
	{
		selected = new CurrencyEntity();
		// Começa com câmbio 1.00 para não gravar a null
		selected.setExchangeRate(BigDecimal.ONE);
	}

	public void prepareEdit(CurrencyEntity entity)
	{
		selected = entity;
	}

	public void save()
	{
		service.save(selected);
		load();
		addMessage("Moeda gravada com sucesso.");
	}

	public void delete(Long id)
	{
		service.delete(id);
		load();
		addMessage("Moeda removida com sucesso.");
	}

	private void addMessage(String message)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
	}

	public List<CurrencyEntity> getItems()
	{
		return items;
	}

	public void setItems(List<CurrencyEntity> items)
	{
		this.items = items;
	}

	public CurrencyEntity getSelected()
	{
		return selected;
	}

	public void setSelected(CurrencyEntity selected)
	{
		this.selected = selected;
	}

	public long getTotalCount()
	{
		return totalCount;
	}
}