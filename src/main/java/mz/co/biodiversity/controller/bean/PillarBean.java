package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.primefaces.PrimeFaces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;
import mz.co.biodiversity.service.IPillarImpactIndicatorService;
import mz.co.biodiversity.service.IPillarService;

@Component("pillarBean")
@Scope("view")
public class PillarBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IPillarService service;

	private List<PillarEntity> items;
	private PillarEntity selected = new PillarEntity();

	private Long viewPillarId;
	private PillarEntity selectedPillar;
	private List<ImpactIndicatorEntity> viewImpactIndicators = new ArrayList<>();
	private List<String> viewSpecificObjectives = new ArrayList<>();

	@Autowired
	private IPillarImpactIndicatorService pillarImpactIndicatorService;

	@Autowired
	private IPillarService pillarService;

	public PillarBean(IPillarService service)
	{
		this.service = service;
	}

	// 👁️ Chamado pelo olho na grelha
	public String goToView(PillarEntity pillar)
	{
		if (pillar == null || pillar.getId() == null)
		{
			return null;
		}
		return "/pages/planning/pillar-view?faces-redirect=true&pillarId=" + pillar.getId();
	}

	// Chamado pela pillar-view.xhtml no <f:viewAction>
	public void initView()
	{
		viewImpactIndicators = new ArrayList<>();
		viewSpecificObjectives = new ArrayList<>();
		selectedPillar = null;

		if (viewPillarId == null)
		{
			return;
		}

		selectedPillar = pillarService.findById(viewPillarId);
		if (selectedPillar == null)
		{
			return;
		}

		// --- Indicadores de Impacto associados (só os gravados) ---
		List<PillarImpactIndicatorEntity> links = pillarImpactIndicatorService.findByPillarId(viewPillarId);
		if (links != null)
		{
			for (PillarImpactIndicatorEntity link : links)
			{
				if (link.getImpactIndicator() != null)
				{
					viewImpactIndicators.add(link.getImpactIndicator());
				}
			}
		}

		// --- Objectivos Específicos (caso existam) ---
		// Se já tens o serviço de objectivos do pilar, carrega aqui.
		// Exemplo, se o teu serviço se chamar pillarObjectiveService:
		// List<PillarObjectiveEntity> objs =
		// pillarObjectiveService.findByPillarId(viewPillarId);
		// for (PillarObjectiveEntity o : objs)
		// viewSpecificObjectives.add(o.getDescription());
		//
		// Por enquanto, se ainda não tens a persistência dos objectivos,
		// a secção fica com "Nenhum objectivo específico registado."
	}

	public String backFromView()
	{
		return "/pages/planning/pillars?faces-redirect=true";
	}

	public List<PillarEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	// ✅ NOMES QUE O pillars.xhtml USA
	public long getTotalCount()
	{
		return getItems().size();
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(p -> "ACTIVE".equals(p.getStatus())).count();
	}

	public long getInactiveCount()
	{
		return getItems().stream().filter(p -> !"ACTIVE".equals(p.getStatus())).count();
	}

	// Alias, caso algum XHTML antigo use total / totalActive
	public long getTotal()
	{
		return getTotalCount();
	}

	public long getTotalActive()
	{
		return getActiveCount();
	}

	public long getTotalInactive()
	{
		return getInactiveCount();
	}

	public void prepareNew()
	{
		selected = new PillarEntity();
		selected.setStatus("ACTIVE");
	}

	public void prepareEdit(PillarEntity p)
	{
		selected = p;
	}

	public void save()
	{
		try
		{
			service.save(selected);
			items = null;
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Pilar guardado com sucesso."));
			PrimeFaces.current().ajax().addCallbackParam("saveFailed", false);
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
			PrimeFaces.current().ajax().addCallbackParam("saveFailed", true);
		}
	}

	// ✅ INATIVAR / ATIVAR
	public void toggleStatus(PillarEntity p)
	{
		if ("ACTIVE".equals(p.getStatus()))
		{
			p.setStatus("INACTIVE");
		} else
		{
			p.setStatus("ACTIVE");
		}
		service.save(p);
		items = null;
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "ACTIVE".equals(p.getStatus()) ? "Pilar ativado." : "Pilar inativado."));
	}

	public String goToImpactIndicators()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Seleciona primeiro um pilar na lista."));
			return null;
		}
		// ✅ CORRIGIDO: era ?id= , agora é ?pillarId= que é o que a página de associação
		// espera
		return "/pages/planning/pillar-impact-indicators?faces-redirect=true&pillarId=" + selected.getId();
	}

	public String goToSpecificObjectives()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Seleciona primeiro um pilar na lista."));
			return null;
		}
		return "/pages/planning/pillar-objectives?faces-redirect=true&pillarId=" + selected.getId();
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Removido", "Pilar removido."));
	}

	public PillarEntity getSelected()
	{
		return selected;
	}

	public void setSelected(PillarEntity selected)
	{
		this.selected = selected;
	}

	// ✅ ALIAS — é isto que resolve o Property [selectedPillar] not found
	// O pillars.xhtml pode usar selectedPillar ou selected, os dois apontam para o
	// mesmo objeto

	public Long getViewPillarId()
	{
		return viewPillarId;
	}

	public void setViewPillarId(Long viewPillarId)
	{
		this.viewPillarId = viewPillarId;
	}

	public PillarEntity getSelectedPillar()
	{
		return selectedPillar;
	}

	public void setSelectedPillar(PillarEntity selectedPillar)
	{
		this.selectedPillar = selectedPillar;
	}

	public List<ImpactIndicatorEntity> getViewImpactIndicators()
	{
		return viewImpactIndicators;
	}

	public void setViewImpactIndicators(List<ImpactIndicatorEntity> viewImpactIndicators)
	{
		this.viewImpactIndicators = viewImpactIndicators;
	}

	public List<String> getViewSpecificObjectives()
	{
		return viewSpecificObjectives;
	}

	public void setViewSpecificObjectives(List<String> viewSpecificObjectives)
	{
		this.viewSpecificObjectives = viewSpecificObjectives;
	}
}