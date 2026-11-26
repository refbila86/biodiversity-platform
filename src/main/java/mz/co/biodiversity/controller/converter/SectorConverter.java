package mz.co.biodiversity.controller.converter;

import org.springframework.stereotype.Component;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.service.ISectorService;

/**
 * Converte Sector <-> id para o <p:selectOneMenu> da Main Unit. Bean Spring: o
 * serviço é injectado pelo construtor.
 */
@Component("sectorConverter")
public class SectorConverter implements Converter<SectorEntity>
{

	private final ISectorService sectorService;

	public SectorConverter(ISectorService sectorService)
	{
		this.sectorService = sectorService;
	}

	@Override
	public SectorEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{
		if (value == null || value.isBlank() || value.equals("null"))
			return null;
		try
		{
			return sectorService.findById(Long.valueOf(value)).orElse(null);
		} catch (NumberFormatException e)
		{
			return null;
		}
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, SectorEntity sector)
	{
		if (sector == null || sector.getId() == null)
			return "";
		return String.valueOf(sector.getId());
	}
}