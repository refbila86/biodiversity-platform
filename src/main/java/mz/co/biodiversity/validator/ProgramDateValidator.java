package mz.co.biodiversity.validator;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;
import java.time.LocalDate;
import java.util.Date;

@FacesValidator("programDateValidator")
public class ProgramDateValidator implements Validator
{

	@Override
	public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException
	{
		if (value == null)
		{
			return;
		}
		LocalDate endDate = toLocalDate(value);
		if (endDate == null)
		{
			return;
		}

		// Procura a partir da raiz da view, não a partir do próprio datePicker
		UIComponent startComponent = context.getViewRoot().findComponent("editForm:f_start_date");
		if (startComponent == null)
		{
			return;
		}
		Object startValue = ((UIInput) startComponent).getValue();
		LocalDate startDate = toLocalDate(startValue);
		if (startDate == null)
		{
			return;
		}

		if (endDate.isBefore(startDate))
		{
			throw new ValidatorException(
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Data de fim inválida", "A data de fim não pode ser antes da data de início."));
		}
	}

	private LocalDate toLocalDate(Object value)
	{
		if (value instanceof LocalDate)
		{
			return (LocalDate) value;
		}
		if (value instanceof Date)
		{
			return ((Date) value).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
		}
		return null;
	}
}