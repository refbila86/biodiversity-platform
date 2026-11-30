package mz.co.biodiversity.controller.converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.service.IProgramService;

@Component("programConverter")
public class ProgramConverter implements Converter<ProgramEntity>
{
	@Autowired
	private IProgramService programService;

	@Override
	public ProgramEntity getAsObject(FacesContext context, UIComponent component, String value)
	{
		if (value == null || value.isBlank() || "null".equals(value))
			return null;
		try
		{
			return programService.findById(Long.valueOf(value)).orElse(null);
		} catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, ProgramEntity value)
	{
		if (value == null || value.getId() == null)
			return "";
		return String.valueOf(value.getId());
	}
}