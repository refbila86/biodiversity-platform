package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import mz.co.biodiversity.controller.bean.InstitutionBean;
import mz.co.biodiversity.model.entity.MainUnitEntity;
import mz.co.biodiversity.service.IMainUnitService;

@FacesConverter(value = "mainUnitConverter")
public class MainUnitConverter implements Converter<MainUnitEntity>
{
	private IMainUnitService getService()
	{
		FacesContext ctx = FacesContext.getCurrentInstance();
		return ctx.getApplication().evaluateExpressionGet(ctx, "#{mainUnitServiceImpl}", IMainUnitService.class);
	}

	@Override
	public MainUnitEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{
		if (value == null || value.isBlank())
		{
			return null;
		}
		try
		{
			Long id = Long.valueOf(value);

			// 1º - Tenta devolver a MESMA instância que está na combobox
			// Isto é que resolve o "Value is not valid"
			try
			{
				InstitutionBean bean = ctx.getApplication().evaluateExpressionGet(ctx, "#{institutionBean}", InstitutionBean.class);
				if (bean != null && bean.getMainUnits() != null)
				{
					for (MainUnitEntity mu : bean.getMainUnits())
					{
						if (mu != null && id.equals(mu.getId()))
						{
							return mu; // mesma instância da lista = validação passa
						}
					}
				}
			} catch (Exception ignored)
			{
				// se não achar no bean, vai à BD
			}

			// 2º - Fallback: vai à BD
			return getService().findById(id).orElse(null);
		} catch (NumberFormatException e)
		{
			return null;
		}
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, MainUnitEntity value)
	{
		if (value == null || value.getId() == null)
		{
			return "";
		}
		return String.valueOf(value.getId());
	}
}