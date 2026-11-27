package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.service.IMeasureUnitService;

@FacesConverter(value = "measureUnitConverter", managed = true)
public class MeasureUnitConverter implements Converter<MeasureUnitEntity>
{

	@Override
	public MeasureUnitEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{
		if (value == null || value.isBlank() || value.equals("null"))
			return null;
		IMeasureUnitService service = ctx.getApplication().evaluateExpressionGet(ctx, "#{measureUnitServiceImpl}", IMeasureUnitService.class);
		return service.findById(Long.valueOf(value));
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, MeasureUnitEntity value)
	{
		if (value == null || value.getId() == null)
			return "";
		return String.valueOf(value.getId());
	}
	
	
}