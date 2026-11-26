package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;
import mz.co.biodiversity.service.IImpactIndicatorService;
import mz.co.biodiversity.service.IPillarImpactIndicatorService;
import mz.co.biodiversity.service.IPillarService;

@Component
@Scope("session")
public class PillarImpactIndicatorBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private IPillarImpactIndicatorService pillarImpactIndicatorService;

	@Autowired
	private IPillarService pillarService;

	@Autowired
	private IImpactIndicatorService impactIndicatorService;

	private Long pillarId;
	private PillarEntity pillar;
	private List<ImpactIndicatorEntity> availableIndicators = new ArrayList<>();
	private List<ImpactIndicatorEntity> associatedIndicators = new ArrayList<>();
	private ImpactIndicatorEntity selectedAvailable;
	private ImpactIndicatorEntity selectedAssociated;
	private java.util.Set<Long> newlyAssociatedIds = new HashSet<>();

	public void init()
	{
		// ✅ CORRIGIDO: sempre que abre a página, limpa o estado anterior
		// senão a grelha de associados fica com os dados do pilar anterior
		this.availableIndicators = new java.util.ArrayList<>();
		this.associatedIndicators = new java.util.ArrayList<>();
		this.newlyAssociatedIds = new java.util.HashSet<>();
		this.selectedAvailable = null;
		this.selectedAssociated = null;

		if (pillarId == null)
		{
			return;
		}

		this.pillar = pillarService.findById(pillarId);

		List<ImpactIndicatorEntity> all = impactIndicatorService.findAll();

		// Carrega os JÁ gravados na base para este pilar
		List<PillarImpactIndicatorEntity> saved = pillarImpactIndicatorService.findByPillarId(pillarId);

		Set<Long> savedIds = saved.stream().map(a -> a.getImpactIndicator().getId()).collect(Collectors.toSet());

		for (ImpactIndicatorEntity ind : all)
		{
			if (savedIds.contains(ind.getId()))
			{
				associatedIndicators.add(ind);
			} else
			{
				availableIndicators.add(ind);
			}
		}
	}

	// ✅ NOVO: chamado pela página de confirmação
	// NÃO limpa associatedIndicators / newlyAssociatedIds
	// senão a confirmação aparecia vazia
	public void initConfirm()
	{
		if (pillarId == null)
		{
			return;
		}
		// Recarrega só o pilar (nome + objectivo + estado)
		if (pillar == null || pillar.getId() == null || !pillar.getId().equals(pillarId))
		{
			pillar = pillarService.findById(pillarId);
		}
		if (availableIndicators == null)
		{
			availableIndicators = new ArrayList<>();
		}
		if (associatedIndicators == null)
		{
			associatedIndicators = new ArrayList<>();
		}
		if (newlyAssociatedIds == null)
		{
			newlyAssociatedIds = new HashSet<>();
		}
		// NÃO chamar init() nem reload() aqui — isso apagava o que foi associado em
		// memória
	}

	public String goToConfirm()
	{
		if (pillar == null || pillar.getId() == null)
		{
			return null;
		}
		return "/pages/planning/pillar-impact-indicators-confirm?faces-redirect=true&pillarId=" + pillar.getId();
	}

	// ✅ NOVO: Voltar da confirmação para a associação — SEM gravar, SEM descartar
	public String backToAssociate()
	{
		if (pillarId == null && pillar != null)
		{
			pillarId = pillar.getId();
		}
		if (pillarId == null)
		{
			return "/pages/planning/pillar-impact-indicators?faces-redirect=true";
		}
		return "/pages/planning/pillar-impact-indicators?faces-redirect=true&pillarId=" + pillarId;
	}

	// ✅ NOVO: Cancelar na confirmação — descarta o que foi feito em memória e volta
	// aos Pilares
	public String cancelConfirm()
	{
		return closeForm();
	}

	// ✅ NOVO: nome que a página de confirmação chama — delega para o confirm() que
	// já tens
	public String confirmAssociations()
	{
		return confirm();
	}

	public void reload()
	{
		// --- DADOS DO PILAR (nome + objectivo) ---
		pillar = pillarService.findById(pillarId);
		if (pillar == null)
		{
			availableIndicators = new ArrayList<>();
			associatedIndicators = new ArrayList<>();
			return;
		}

		// --- INDICADORES JÁ ASSOCIADOS A ESTE PILAR ---
		List<PillarImpactIndicatorEntity> links = pillarImpactIndicatorService.findByPillarId(pillarId);

		Set<Long> associatedIds = new HashSet<>();
		associatedIndicators = new ArrayList<>();
		for (PillarImpactIndicatorEntity link : links)
		{
			if (link.getImpactIndicator() != null && link.getImpactIndicator().getId() != null)
			{
				associatedIds.add(link.getImpactIndicator().getId());
				associatedIndicators.add(link.getImpactIndicator());
			}
		}

		// --- INDICADORES CADASTRADOS AINDA NÃO ASSOCIADOS ---
		// Aqui listamos TODOS os cadastrados, não só os activos
		availableIndicators = new ArrayList<>();
		List<ImpactIndicatorEntity> all = impactIndicatorService.findAll();
		if (all != null)
		{
			for (ImpactIndicatorEntity indicator : all)
			{
				if (indicator == null || indicator.getId() == null)
				{
					continue;
				}
				if (associatedIds.contains(indicator.getId()))
				{
					continue; // já está na coluna da direita
				}
				availableIndicators.add(indicator);
			}
		}

		selectedAvailable = null;
		selectedAssociated = null;
	}

	public void associates()
	{
		if (pillarId == null || selectedAvailable == null || selectedAvailable.getId() == null)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Seleciona um indicador disponível primeiro.");
			return;
		}
		pillarImpactIndicatorService.associate(pillarId, selectedAvailable.getId());
		addMessage(FacesMessage.SEVERITY_INFO, "Indicador associado com sucesso.");
		reload();
	}

	public void associate()
	{
		if (selectedAvailable == null)
		{
			return;
		}
		// Tira da esquerda, mete na direita — SÓ EM MEMÓRIA
		availableIndicators.remove(selectedAvailable);
		associatedIndicators.add(selectedAvailable);
		newlyAssociatedIds.add(selectedAvailable.getId());
		selectedAvailable = null;
	}

	public void removeAssociation()
	{
		if (selectedAssociated == null)
		{
			return;
		}
		// Tira da direita, devolve para a esquerda — SÓ EM MEMÓRIA
		associatedIndicators.remove(selectedAssociated);
		availableIndicators.add(selectedAssociated);
		newlyAssociatedIds.remove(selectedAssociated.getId());
		selectedAssociated = null;
	}

	public void removeAssociations()
	{
		if (pillarId == null || selectedAssociated == null || selectedAssociated.getId() == null)
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Seleciona um indicador associado primeiro.");
			return;
		}
		pillarImpactIndicatorService.removeAssociation(pillarId, selectedAssociated.getId());
		addMessage(FacesMessage.SEVERITY_INFO, "Associação removida com sucesso.");
		reload();
	}

	private void addMessage(FacesMessage.Severity severity, String summary)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, null));
	}

	public int getAvailableCount()
	{
		return availableIndicators == null ? 0 : availableIndicators.size();
	}

	public int getAssociatedCount()
	{
		if (associatedIndicators == null)
		{
			return 0;
		}
		return associatedIndicators.size();
	}

	public int getTotalCount()
	{
		return getAvailableCount() + getAssociatedCount();
	}

	// ✅ CHAMADO AO FECHAR / VOLTAR SEM CONFIRMAR
	public String closeForm()
	{
		// Devolve TODOS os associados para a grelha de existentes
		// e NÃO grava nada — descarta o que foi feito nesta sessão
		if (associatedIndicators != null && availableIndicators != null)
		{
			// Só devolve os que foram associados NESTA sessão e ainda não estavam gravados
			// Os que já estavam gravados antes ficam onde estavam
			for (ImpactIndicatorEntity ind : new java.util.ArrayList<>(associatedIndicators))
			{
				if (newlyAssociatedIds.contains(ind.getId()))
				{
					associatedIndicators.remove(ind);
					availableIndicators.add(ind);
				}
			}
		}
		newlyAssociatedIds.clear();
		selectedAvailable = null;
		selectedAssociated = null;

		return "/pages/planning/pillars?faces-redirect=true";
	}

	// ✅ CHAMADO NO CONFIRMAR — SÓ AQUI GRAVA
	public String confirm()
	{
		if (pillar != null && newlyAssociatedIds != null)
		{
			for (Long indicatorId : newlyAssociatedIds)
			{
				ImpactIndicatorEntity indicator = impactIndicatorService.findById(indicatorId);
				if (indicator == null)
				{
					continue;
				}

				PillarImpactIndicatorEntity assoc = new PillarImpactIndicatorEntity();
				assoc.setPillar(pillar);
				assoc.setImpactIndicator(indicator);

				// ✅ COPIA O ANO DO INDICADOR — é o ImpactIndicatorBean que já o grava
				// Se por algum motivo o indicador vier sem ano, usa o ano corrente
				if (indicator.getYear() != null)
				{
					assoc.setYear(indicator.getYear());
				} else
				{
					assoc.setYear(java.time.Year.now().getValue());
				}

				pillarImpactIndicatorService.save(assoc);
			}
		}
		newlyAssociatedIds.clear();
		return "/pages/planning/pillars?faces-redirect=true";
	}
	// --- Getters / Setters ---

	public Long getPillarId()
	{
		return pillarId;
	}

	public void setPillarId(Long pillarId)
	{
		this.pillarId = pillarId;
	}

	public PillarEntity getPillar()
	{
		return pillar;
	}

	public void setPillar(PillarEntity pillar)
	{
		this.pillar = pillar;
	}

	public List<ImpactIndicatorEntity> getAvailableIndicators()
	{
		return availableIndicators;
	}

	public void setAvailableIndicators(List<ImpactIndicatorEntity> availableIndicators)
	{
		this.availableIndicators = availableIndicators;
	}

	public List<ImpactIndicatorEntity> getAssociatedIndicators()
	{
		return associatedIndicators;
	}

	public void setAssociatedIndicators(List<ImpactIndicatorEntity> associatedIndicators)
	{
		this.associatedIndicators = associatedIndicators;
	}

	public ImpactIndicatorEntity getSelectedAvailable()
	{
		return selectedAvailable;
	}

	public void setSelectedAvailable(ImpactIndicatorEntity selectedAvailable)
	{
		this.selectedAvailable = selectedAvailable;
	}

	public ImpactIndicatorEntity getSelectedAssociated()
	{
		return selectedAssociated;
	}

	public void setSelectedAssociated(ImpactIndicatorEntity selectedAssociated)
	{
		this.selectedAssociated = selectedAssociated;
	}
}