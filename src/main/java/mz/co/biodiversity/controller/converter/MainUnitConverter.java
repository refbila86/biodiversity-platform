
package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import mz.co.biodiversity.controller.bean.InstitutionBean;
import mz.co.biodiversity.model.entity.MainUnitEntity;
import mz.co.biodiversity.service.IMainUnitService;

@FacesConverter(value = "mainUnitConverter", managed = true)
public class MainUnitConverter implements Converter<MainUnitEntity>
{

	private IMainUnitService getService(FacesContext ctx)
	{
		return ctx.getApplication().evaluateExpressionGet(ctx, "#{mainUnitServiceImpl}", IMainUnitService.class);
	}

	@Override
	public MainUnitEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{

		if (value == null || value.isBlank() || "null".equals(value.trim()))
		{
			return null;
		}

		String v = value.trim();

		// 1. Se for um ID, procura primeiro na lista da combobox.
		if (v.matches("\\d+"))
		{

			Long id;

			try
			{
				id = Long.valueOf(v);
			} catch (NumberFormatException e)
			{
				return null;
			}

			// Recupera a mesma instância existente no InstitutionBean.
			try
			{
				InstitutionBean bean = ctx.getApplication().evaluateExpressionGet(ctx, "#{institutionBean}", InstitutionBean.class);

				if (bean != null && bean.getMainUnits() != null)
				{

					for (MainUnitEntity mu : bean.getMainUnits())
					{

						if (mu != null && id.equals(mu.getId()))
						{
							return mu;
						}
					}
				}

			} catch (Exception ignored)
			{
				// Continua para a consulta à base de dados.
			}

			// 2. Caso não encontre na lista, consulta a BD.
			IMainUnitService service = getService(ctx);

			if (service == null)
			{
				return null;
			}

			return service.findById(id).orElse(null);
		}

		// 3. Se não for ID, considera texto digitado (unidade privada).
		MainUnitEntity mainUnit = new MainUnitEntity();
		mainUnit.setDescription(v);

		return mainUnit;
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, MainUnitEntity value)
	{

		if (value == null)
		{
			return "";
		}

		// Unidade já persistida: devolve o ID.
		if (value.getId() != null)
		{
			return String.valueOf(value.getId());
		}

		// Unidade privada ainda não persistida: devolve a descrição.
		return value.getDescription() != null ? value.getDescription() : "";
	}
}
