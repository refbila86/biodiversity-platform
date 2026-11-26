package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import mz.co.biodiversity.controller.bean.ProgramBean;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.service.IInstitutionService;

@FacesConverter(value = "institutionConverter")
public class InstitutionConverter implements Converter<InstitutionEntity>
{
	private IInstitutionService getService()
	{
		FacesContext ctx = FacesContext.getCurrentInstance();
		return ctx.getApplication().evaluateExpressionGet(ctx, "#{institutionServiceImpl}", IInstitutionService.class);
	}

	@Override
	public InstitutionEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{
		if (value == null || value.isBlank())
		{
			return null;
		}
		try
		{
			Long id = Long.valueOf(value);

			// 1º - MESMA instância da combobox
			try
			{
				ProgramBean bean = ctx.getApplication().evaluateExpressionGet(ctx, "#{programBean}", ProgramBean.class);
				if (bean != null && bean.getInstitutions() != null)
				{
					for (InstitutionEntity inst : bean.getInstitutions())
					{
						if (inst != null && id.equals(inst.getId()))
						{
							return inst;
						}
					}
				}
			} catch (Exception ignored)
			{
			}

			// 2º - Fallback BD
			return getService().findById(id).orElse(null);
		} catch (NumberFormatException e)
		{
			return null;
		}
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, InstitutionEntity value)
	{
		if (value == null || value.getId() == null)
		{
			return "";
		}
		return String.valueOf(value.getId());
	}
}