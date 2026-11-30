package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.primefaces.PrimeFaces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.PillarSpecificObjectiveEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IPillarImpactIndicatorService;
import mz.co.biodiversity.service.IPillarService;
import mz.co.biodiversity.service.IPillarSpecificObjectiveService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("pillarBean")
@Scope("view")
public class PillarBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	private final IPillarService service;

	private final IPillarImpactIndicatorService pillarImpactIndicatorService;

	private final IPillarSpecificObjectiveService pillarSpecificObjectiveService;

	private List<PillarEntity> items;

	private PillarEntity selected = new PillarEntity();

	private Long viewPillarId;

	private PillarEntity selectedPillar;

	private List<ImpactIndicatorEntity> viewImpactIndicators = new ArrayList<>();

	private List<String> viewSpecificObjectives = new ArrayList<>();

	private List<PillarSpecificObjectiveEntity> viewSpecificObjectiveItems = new ArrayList<>();

	@Autowired
	private IUserAccountService userAccountService;

	// =========================================================
	// CONSTRUCTOR INJECTION
	// =========================================================

	public PillarBean(IPillarService service, IPillarImpactIndicatorService pillarImpactIndicatorService,
			IPillarSpecificObjectiveService pillarSpecificObjectiveService)
	{

		this.service = service;
		this.pillarImpactIndicatorService = pillarImpactIndicatorService;
		this.pillarSpecificObjectiveService = pillarSpecificObjectiveService;
	}

	// =========================================================
	// NAVIGATION
	// =========================================================

	/**
	 * Navega para a página de visualização do pilar.
	 */
	public String goToView(PillarEntity pillar)
	{

		if (pillar == null || pillar.getId() == null)
		{
			return null;
		}

		return "/pages/planning/pillar-view?faces-redirect=true&pillarId=" + pillar.getId();
	}

	/**
	 * Navega para a lista de pilares.
	 */
	public String backFromView()
	{

		return "/pages/planning/pillars?faces-redirect=true";
	}

	/**
	 * Navega para a associação dos indicadores de impacto.
	 */
	public String goToImpactIndicators()
	{

		if (selected == null || selected.getId() == null)
		{

			addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Selecciona primeiro um pilar na lista.");

			return null;
		}

		return "/pages/planning/pillar-impact-indicators" + "?faces-redirect=true&pillarId=" + selected.getId();
	}

	/**
	 * Navega para os objectivos específicos.
	 */
	public String goToSpecificObjectives()
	{

		if (selected == null || selected.getId() == null)
		{

			addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Selecciona primeiro um pilar na lista.");

			return null;
		}

		if ("INACTIVE".equals(selected.getStatus()))
		{

			addMessage(FacesMessage.SEVERITY_WARN, "Pilar inactivo", "Activa este pilar primeiro para incluir objectivos específicos.");

			return null;
		}

		return "/pages/planning/pillar-specific-objectives" + "?faces-redirect=true&pillarId=" + selected.getId();
	}

	// =========================================================
	// VIEW INITIALIZATION
	// =========================================================

	/**
	 * Carrega os dados do pilar seleccionado para visualização.
	 */
	public void initView()
	{

		viewImpactIndicators = new ArrayList<>();
		viewSpecificObjectives = new ArrayList<>();
		viewSpecificObjectiveItems = new ArrayList<>();
		selectedPillar = null;

		if (viewPillarId == null)
		{
			return;
		}

		try
		{

			selectedPillar = service.findById(viewPillarId);

			if (selectedPillar == null)
			{

				addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "O pilar solicitado não foi encontrado.");

				return;
			}

			// Carregar indicadores de impacto associados.

			List<PillarImpactIndicatorEntity> links = pillarImpactIndicatorService.findByPillarId(viewPillarId);

			if (links != null)
			{

				for (PillarImpactIndicatorEntity link : links)
				{

					if (link != null && link.getImpactIndicator() != null)
					{

						viewImpactIndicators.add(link.getImpactIndicator());
					}
				}
			}

			// Carregar objectivos específicos associados.
			// Só aparecem os que já foram confirmados / gravados.
			// Os pendentes (ainda não confirmados) não aparecem aqui.

			List<PillarSpecificObjectiveEntity> objectives = pillarSpecificObjectiveService.findByPillarId(viewPillarId);

			if (objectives != null)
			{

				viewSpecificObjectiveItems.addAll(objectives);

				for (PillarSpecificObjectiveEntity objective : objectives)
				{

					if (objective != null && objective.getDescription() != null)
					{

						viewSpecificObjectives.add(objective.getDescription());
					}
				}
			}

		} catch (Exception e)
		{

			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível carregar os dados do pilar.");

			e.printStackTrace();
		}
	}

	// =========================================================
	// LISTING
	// =========================================================

	/**
	 * Devolve todos os pilares.
	 */
	public List<PillarEntity> getItems()
	{

		if (items == null)
		{
			items = service.findAll();
		}

		return items;
	}

	/**
	 * Total de pilares.
	 */
	public long getTotalCount()
	{

		return getItems().size();
	}

	/**
	 * Total de pilares activos.
	 */
	public long getActiveCount()
	{

		return getItems().stream().filter(Objects::nonNull).filter(p -> "ACTIVE".equals(p.getStatus())).count();
	}

	/**
	 * Total de pilares inactivos.
	 */
	public long getInactiveCount()
	{

		return getItems().stream().filter(Objects::nonNull).filter(p -> !"ACTIVE".equals(p.getStatus())).count();
	}

	// =========================================================
	// ALIASES - COMPATIBILIDADE COM XHTML
	// =========================================================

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

	// =========================================================
	// CREATE / UPDATE
	// =========================================================

	/**
	 * Prepara um novo pilar.
	 */
	public void prepareNew()
	{

		selected = new PillarEntity();

		selected.setStatus("ACTIVE");
	}

	/**
	 * Prepara a edição de um pilar.
	 */
	public void prepareEdit(PillarEntity pillar)
	{

		if (pillar != null)
		{
			selected = pillar;
		}
	}

	/**
	 * Guarda um novo pilar ou actualiza um existente.
	 */
	public void save()
	{

		try
		{

			if (selected == null)
			{

				addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Nenhum pilar seleccionado.");

				PrimeFaces.current().ajax().addCallbackParam("saveFailed", true);

				return;
			}
			selected.setCreatedBy(getCurrentUserId());
			selected.setYear(getCurrentYear());
			service.save(selected);

			items = null;

			addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Pilar guardado com sucesso.");

			PrimeFaces.current().ajax().addCallbackParam("saveFailed", false);

		} catch (Exception e)
		{

			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível guardar o pilar: " + e.getMessage());

			PrimeFaces.current().ajax().addCallbackParam("saveFailed", true);

			e.printStackTrace();
		}
	}

	private Long getCurrentUserId()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
			return null;

		String login = auth.getName();
		UserAccountEntity user = userAccountService.findByEmail(login).orElse(null);
		if (user == null)
			user = userAccountService.findByUsername(login).orElse(null);
		return user != null ? user.getId() : null;
	}

	public int getCurrentYear()
	{
		return Year.now().getValue();
	}

	// =========================================================
	// ACTIVATE / DEACTIVATE
	// =========================================================

	/**
	 * Activa ou inactiva um pilar.
	 */
	public void toggleStatus(PillarEntity pillar)
	{

		if (pillar == null || pillar.getId() == null)
		{

			addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Pilar inválido.");

			return;
		}

		String previousStatus = pillar.getStatus();

		try
		{

			if ("ACTIVE".equals(previousStatus))
			{

				pillar.setStatus("INACTIVE");

			} else
			{

				pillar.setStatus("ACTIVE");
			}

			service.save(pillar);

			items = null;

			addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "ACTIVE".equals(pillar.getStatus()) ? "Pilar activado." : "Pilar inactivado.");

		} catch (Exception e)
		{

			pillar.setStatus(previousStatus);

			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível alterar o estado do pilar.");

			e.printStackTrace();
		}
	}

	// =========================================================
	// DELETE
	// =========================================================

	/**
	 * Remove um pilar.
	 */
	public void delete(Long id)
	{

		if (id == null)
		{

			addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Identificador do pilar inválido.");

			return;
		}

		try
		{

			service.deleteById(id);

			items = null;

			if (selected != null && id.equals(selected.getId()))
			{

				selected = new PillarEntity();
			}

			addMessage(FacesMessage.SEVERITY_INFO, "Removido", "Pilar removido com sucesso.");

		} catch (Exception e)
		{

			addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível remover o pilar. Verifica se existem registos associados.");

			e.printStackTrace();
		}
	}

	// =========================================================
	// MESSAGE HELPER
	// =========================================================

	private void addMessage(FacesMessage.Severity severity, String summary, String detail)
	{

		FacesContext context = FacesContext.getCurrentInstance();

		if (context != null)
		{

			context.addMessage(null, new FacesMessage(severity, summary, detail));
		}
	}

	// =========================================================
	// GETTERS AND SETTERS
	// =========================================================

	public PillarEntity getSelected()
	{
		return selected;
	}

	public void setSelected(PillarEntity selected)
	{
		this.selected = selected;
	}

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

	public List<PillarSpecificObjectiveEntity> getViewSpecificObjectiveItems()
	{
		return viewSpecificObjectiveItems;
	}

	public void setViewSpecificObjectiveItems(List<PillarSpecificObjectiveEntity> viewSpecificObjectiveItems)
	{
		this.viewSpecificObjectiveItems = viewSpecificObjectiveItems;
	}

}