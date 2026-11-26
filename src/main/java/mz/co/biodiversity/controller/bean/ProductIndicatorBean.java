package mz.co.biodiversity.controller.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.service.IMeasureUnitService;
import mz.co.biodiversity.service.IProductIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.io.Serializable;
import java.time.Year;
import java.util.List;

@Component("productIndicatorBean")
@Scope("session")
public class ProductIndicatorBean implements Serializable
{

	@Autowired
	private IProductIndicatorService service;

	@Autowired
	private IMeasureUnitService measureUnitService;

	private List<ProductIndicatorEntity> items;
	private List<ProductIndicatorEntity> filteredItems;
	private List<MeasureUnitEntity> measureUnits;
	private ProductIndicatorEntity selected = new ProductIndicatorEntity();
	private Long id;

	// Ano actual fixo - usado no ecra e no save()
	public int getCurrentYear()
	{
		return Year.now().getValue();
	}

	public List<ProductIndicatorEntity> getItems()
	{
		if (items == null)
			items = service.findAll();
		return items;
	}

	public List<MeasureUnitEntity> getMeasureUnits()
	{
		// Sempre vai buscar a lista actual de unidades
		if (measureUnits == null)
			measureUnits = measureUnitService.findAll();
		return measureUnits;
	}

	// Forca recarregar unidades quando abrir o dialogo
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
		selected = new ProductIndicatorEntity();
		selected.setActive(true);
		selected.setYear(getCurrentYear());
		reloadMeasureUnits();
	}

	public void prepareEdit(ProductIndicatorEntity p)
	{
		selected = p;
		// Ao editar tambem fixa no ano actual
		selected.setYear(getCurrentYear());
		reloadMeasureUnits();
	}

	public void load()
	{
		if (id != null)
		{
			ProductIndicatorEntity found = service.findById(id);
			if (found != null)
				selected = found;
		}
	}

	public String save()
	{
		try
		{
			// Trava o ano: ignora o que vier do ecra, grava sempre o ano actual
			selected.setYear(getCurrentYear());
			if (selected.getActive() == null)
				selected.setActive(true);
			service.save(selected);
			items = null;
			measureUnits = null;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Indicador de Produto guardado com sucesso."));
			return "/pages/indicators/product-indicator?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
			return null;
		}
	}

	public void delete(ProductIndicatorEntity p)
	{
		service.deleteById(p.getId());
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Removido", "Indicador de Produto removido."));
	}

	public List<ProductIndicatorEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<ProductIndicatorEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public ProductIndicatorEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ProductIndicatorEntity selected)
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