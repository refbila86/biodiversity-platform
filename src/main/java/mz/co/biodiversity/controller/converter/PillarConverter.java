package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import mz.co.biodiversity.controller.bean.ProgramBean;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.service.IPillarService;

// SEM @Component, SEM @Autowired - igual ao MainUnitConverter
@FacesConverter(value = "pillarConverter")
public class PillarConverter implements Converter<PillarEntity>
{
	private IPillarService getService()
	{
		FacesContext ctx = FacesContext.getCurrentInstance();
		return ctx.getApplication().evaluateExpressionGet(ctx, "#{pillarServiceImpl}", IPillarService.class);
	}

	@Override
	public PillarEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{
		if (value == null || value.isBlank())
		{
			return null;
		}
		try
		{
			Long id = Long.valueOf(value);

			// 1º - Devolve a MESMA instância que está na combobox (evita Value is not
			// valid)
			try
			{
				ProgramBean bean = ctx.getApplication().evaluateExpressionGet(ctx, "#{programBean}", ProgramBean.class);
				if (bean != null && bean.getPillars() != null)
				{
					for (PillarEntity p : bean.getPillars())
					{
						if (p != null && id.equals(p.getId()))
						{
							return p;
						}
					}
				}
			} catch (Exception ignored)
			{
			}

			// 2º - Fallback: vai à BD
			return getService().findById(id);
		} catch (NumberFormatException e)
		{
			return null;
		}
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, PillarEntity value)
	{
		if (value == null || value.getId() == null)
		{
			return "";
		}
		return String.valueOf(value.getId());
	}
}