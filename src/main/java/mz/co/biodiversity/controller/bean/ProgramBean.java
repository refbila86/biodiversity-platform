package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IPillarService;
import mz.co.biodiversity.service.IProgramService;

@Component("programBean")
@Scope("view")
public class ProgramBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IProgramService service;
	private final IPillarService pillarService;
	private final IInstitutionService institutionService;

	// ✅ AGORA O items EXISTE
	private List<ProgramEntity> items;
	private List<PillarEntity> pillars;
	private List<InstitutionEntity> institutions;

	private ProgramEntity selected = new ProgramEntity();
	private Long id;

	public ProgramBean(IProgramService service, IPillarService pillarService, IInstitutionService institutionService)
	{
		this.service = service;
		this.pillarService = pillarService;
		this.institutionService = institutionService;
	}

	@PostConstruct
	public void init()
	{
		items = null;
	}

	public List<ProgramEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	public List<PillarEntity> getPillars()
	{
		if (pillars == null)
		{
			pillars = pillarService.findAll();
		}
		return pillars;
	}

	public List<InstitutionEntity> getInstitutions()
	{
		if (institutions == null)
		{
			institutions = institutionService.findAll();
		}
		return institutions;
	}

	public void load()
	{
		if (id != null)
		{
			selected = service.findById(id).orElse(new ProgramEntity());
		} else
		{
			selected = new ProgramEntity();
		}
	}

	public void onRowDblSelect(org.primefaces.event.SelectEvent<ProgramEntity> event) throws java.io.IOException
	{
		ProgramEntity p = event.getObject();
		if (p != null && p.getId() != null)
		{
			FacesContext.getCurrentInstance().getExternalContext().redirect("programs-include.xhtml?id=" + p.getId());
		}
	}

	public String save()
	{
		if (selected.getPillar() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a um pilar."));
			return null;
		}
		if (selected.getInstitution() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a uma instituição."));
			return null;
		}

		// ✅ MÁSCARA ###NN - 3 letras maiúsculas + números de 01 a 99
		// Normaliza primeiro: tira espaços e passa para maiúsculas
		if (selected.getCode() != null)
		{
			selected.setCode(selected.getCode().trim().toUpperCase());
		}
		if (selected.getCode() == null || !selected.getCode().matches("^[A-Z]{3}(0[1-9]|[1-9][0-9])$"))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Código inválido. Use o formato ###NN: 3 letras maiúsculas + números de 01 a 99. Ex: ABC12"));
			return null;
		}

		// ✅ PREENCHE AUTOMATICAMENTE - NÃO VEM DO FORMULÁRIO
		if (selected.getId() == null)
		{
			// Novo programa
			if (selected.getCreated_by_id() == null)
			{
				selected.setCreated_by_id(1L);
			}
			if (selected.getCreated_at() == null)
			{
				selected.setCreated_at(java.time.LocalDateTime.now());
			}
			if (selected.getStatus() == null)
			{
				selected.setStatus("ACTIVE");
			}
		} else
		{
			// Edição
			if (selected.getUpdated_at() == null)
			{
				// selected.setUpdated_by_id(1L); // TODO: depois trocar pelo ID do utilizador
				// logado
			}
			selected.setUpdatedAt(java.time.LocalDateTime.now());
		}

		service.save(selected);
		items = null;
		return "/pages/planning/programs?faces-redirect=true";
	}

	public String getStartDateFormatted()
	{
		if (selected == null || selected.getStart_date() == null)
		{
			return "";
		}
		return selected.getStart_date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public String getEndDateFormatted()
	{
		if (selected == null || selected.getEnd_date() == null)
		{
			return "";
		}
		return selected.getEnd_date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public void goToIndicators() throws java.io.IOException
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um programa."));
			return;
		}
		FacesContext.getCurrentInstance().getExternalContext().redirect("program-indicators.xhtml?programId=" + selected.getId());
	}

	public void goToObjectives() throws java.io.IOException
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um programa."));
			return;
		}
		FacesContext.getCurrentInstance().getExternalContext().redirect("program-objectives.xhtml?programId=" + selected.getId());
	}

	public void toggleStatus(ProgramEntity p)
	{
		if ("ACTIVE".equals(p.getStatus()))
		{
			p.setStatus("INACTIVE");
		} else
		{
			p.setStatus("ACTIVE");
		}
		// ✅ ADICIONADO: atualiza data de alteração ao inativar/ativar
		p.setUpdatedAt(java.time.LocalDateTime.now());
		service.save(p);
		items = null; // recalcula activeCount / inactiveCount
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "ACTIVE".equals(p.getStatus()) ? "Programa ativado." : "Programa inativado."));
	}

	public String saved()
	{
		if (selected.getPillar() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a um pilar."));
			return null;
		}
		if (selected.getInstitution() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a uma instituição."));
			return null;
		}

		service.save(selected);
		items = null; // ✅ agora resolve, porque items existe
		return "/pages/planning/programs?faces-redirect=true";
	}

	public void delete(Long id)
	{
		service.deleteById(id);
		items = null;
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(p -> "ACTIVE".equals(p.getStatus())).count();
	}

	public List<PillarEntity> getActivePillars()
	{
		return getPillars().stream().filter(p -> "ACTIVE".equals(p.getStatus())).toList();
	}

	public List<InstitutionEntity> getActiveInstitutions()
	{
		return getInstitutions().stream().filter(i -> "ACTIVE".equals(i.getStatus())).toList();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	// ✅ ADICIONADO: total para o cartão Total, sem mexer nos outros contadores
	public long getTotalCount()
	{
		return getItems().size();
	}

	// getters / setters
	public ProgramEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ProgramEntity selected)
	{
		this.selected = selected;
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}
}