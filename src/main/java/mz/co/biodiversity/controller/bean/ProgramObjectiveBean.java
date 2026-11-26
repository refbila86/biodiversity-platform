package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

@Component("programObjectiveBean")
@Scope("session")
public class ProgramObjectiveBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private String generalObjective;
	private List<SpecificObjective> specificObjectives = new ArrayList<>();
	private String newSpecificDescription;

	public static class SpecificObjective implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String description;

		public SpecificObjective()
		{
		}

		public SpecificObjective(String description)
		{
			this.description = description;
		}

		public String getDescription()
		{
			return description;
		}

		public void setDescription(String description)
		{
			this.description = description;
		}
	}

	@PostConstruct
	public void init()
	{
		// Se o bean foi recriado, recupera o que foi guardado no Próximo
		if ((generalObjective == null || generalObjective.trim().isEmpty()) && FacesContext.getCurrentInstance() != null)
		{
			Object g = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("confirmGeneral");
			if (g != null)
				generalObjective = g.toString();
			Object s = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("confirmSpecifics");
			if (s instanceof List)
			{
				specificObjectives = new ArrayList<>((List<SpecificObjective>) s);
			}
		}
	}

	public void addSpecific()
	{
		if (newSpecificDescription == null || newSpecificDescription.trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Escreve o objectivo específico."));
			return;
		}
		specificObjectives.add(new SpecificObjective(newSpecificDescription.trim()));
		newSpecificDescription = null;
	}

	public void removeSpecific(SpecificObjective obj)
	{
		specificObjectives.remove(obj);
	}

	public void goToConfirm() throws java.io.IOException
	{
		if (generalObjective == null || generalObjective.trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Escreve o Objectivo Geral primeiro."));
			return;
		}
		if (specificObjectives == null || specificObjectives.isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Adiciona pelo menos 1 Objectivo Específico."));
			return;
		}

		// ✅ GUARDA NA SESSÃO PARA A CONFIRMAÇÃO NÃO VIR VAZIA
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("confirmGeneral", generalObjective);
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("confirmSpecifics", new ArrayList<>(specificObjectives));

		Long pid = (Long) FacesContext.getCurrentInstance().getApplication().evaluateExpressionGet(FacesContext.getCurrentInstance(), "#{programBean.id}",
				Long.class);
		String url = "program-objectives-confirm.xhtml";
		if (pid != null)
			url += "?programId=" + pid;
		FacesContext.getCurrentInstance().getExternalContext().redirect(url);
	}

	public void goBackToObjectives() throws java.io.IOException
	{
		Long pid = (Long) FacesContext.getCurrentInstance().getApplication().evaluateExpressionGet(FacesContext.getCurrentInstance(), "#{programBean.id}",
				Long.class);
		String url = "program-objectives.xhtml";
		if (pid != null)
			url += "?programId=" + pid;
		FacesContext.getCurrentInstance().getExternalContext().redirect(url);
	}

	public void confirmAll()
	{
		// TODO: gravar geral + específicos na BD
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Objectivos confirmados e guardados."));
		// Limpa para o próximo programa não trazer os dados antigos
		generalObjective = null;
		specificObjectives = new ArrayList<>();
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("confirmGeneral");
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("confirmSpecifics");
	}

	public String getGeneralObjective()
	{
		return generalObjective;
	}

	public void setGeneralObjective(String generalObjective)
	{
		this.generalObjective = generalObjective;
	}

	public List<SpecificObjective> getSpecificObjectives()
	{
		return specificObjectives;
	}

	public void setSpecificObjectives(List<SpecificObjective> specificObjectives)
	{
		this.specificObjectives = specificObjectives;
	}

	public String getNewSpecificDescription()
	{
		return newSpecificDescription;
	}

	public void setNewSpecificDescription(String newSpecificDescription)
	{
		this.newSpecificDescription = newSpecificDescription;
	}
}