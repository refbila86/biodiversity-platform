package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.service.IProductIndicatorService;

@Component
@FacesConverter(value = "productIndicatorConverter", managed = true)
public class ProductIndicatorConverter implements Converter<ProductIndicatorEntity>
{

	@Autowired
	private IProductIndicatorService service;

	@Override
	public ProductIndicatorEntity getAsObject(FacesContext context, UIComponent component, String value)
	{
		if (value == null || value.isBlank())
			return null;
		return service.findById(Long.valueOf(value));
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, ProductIndicatorEntity value)
	{
		if (value == null || value.getId() == null)
			return "";
		return String.valueOf(value.getId());
	}
}