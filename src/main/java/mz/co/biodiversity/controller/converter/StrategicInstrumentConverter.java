package mz.co.biodiversity.controller.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.servlet.ServletContext;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

@FacesConverter(value = "strategicInstrumentConverter", managed = true)
public class StrategicInstrumentConverter implements Converter<StrategicInstrumentEntity>
{

	/**
	 * NÃO usar @Autowired aqui. O converter é instanciado pelo JSF, não pelo
	 * Spring, por isso o @Autowired ficava sempre a null. Vamos buscar o serviço ao
	 * contexto do Spring na hora.
	 */
	private IStrategicInstrumentService getService()
	{
		FacesContext context = FacesContext.getCurrentInstance();
		if (context == null)
			return null;

		// 1. Tenta pelo EL do Spring — nome do bean do serviço
		try
		{
			Object bean = context.getApplication().evaluateExpressionGet(context, "#{strategicInstrumentService}", Object.class);
			if (bean instanceof IStrategicInstrumentService)
				return (IStrategicInstrumentService) bean;
		} catch (Exception e)
		{
			// cai para o passo 2
		}

		// 2. Tenta pelo WebApplicationContext do Spring
		try
		{
			ServletContext servletContext = (ServletContext) context.getExternalContext().getContext();
			WebApplicationContext springContext = WebApplicationContextUtils.getRequiredWebApplicationContext(servletContext);
			return springContext.getBean(IStrategicInstrumentService.class);
		} catch (Exception e)
		{
			return null;
		}
	}

	@Override
	public StrategicInstrumentEntity getAsObject(FacesContext context, UIComponent component, String value)
	{
		if (value == null || value.trim().isEmpty() || "null".equals(value))
			return null;

		IStrategicInstrumentService service = getService();
		if (service == null)
			return null;

		try
		{
			return service.findById(Long.valueOf(value)).orElse(null);
		} catch (NumberFormatException e)
		{
			return null;
		}
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, StrategicInstrumentEntity value)
	{
		if (value == null || value.getId() == null)
			return "";
		return String.valueOf(value.getId());
	}
}