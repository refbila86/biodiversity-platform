package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import org.springframework.web.jsf.FacesContextUtils;
import mz.co.biodiversity.model.entity.FundingSourceEntity;
import mz.co.biodiversity.service.IFundingSourceService;

@FacesConverter("fundingSourceConverter")
public class FundingSourceConverter implements Converter<FundingSourceEntity>
{

	private IFundingSourceService service(FacesContext ctx)
	{
		return FacesContextUtils.getWebApplicationContext(ctx).getBean(IFundingSourceService.class);
	}

	@Override
	public FundingSourceEntity getAsObject(FacesContext ctx, UIComponent comp, String value)
	{
		if (value == null || value.isEmpty() || "null".equals(value))
		{
			return null;
		}
		return service(ctx).findById(Long.valueOf(value)).orElse(null);
	}

	@Override
	public String getAsString(FacesContext ctx, UIComponent comp, FundingSourceEntity value)
	{
		if (value == null || value.getId() == null)
		{
			return "";
		}
		return String.valueOf(value.getId());
	}
}