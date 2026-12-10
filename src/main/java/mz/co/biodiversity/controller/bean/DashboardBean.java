package mz.co.biodiversity.controller.bean;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionExecutionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.model.enums.ActionTypeEnum;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.IActionBudgetService;
import mz.co.biodiversity.service.IActionExecutionService;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.ISectorService;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import mz.co.biodiversity.service.ITargetService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("dashboardBean")
@RequestScope
public class DashboardBean implements Serializable
{
	private static final long serialVersionUID = 1L;
	private static final ObjectMapper MAPPER = new ObjectMapper();
	// Admin = instituição logada com código UGB 35A000141 (super-UGB). Vê tudo.
	private static final String ADMIN_UGB_CODE = "35A000141";

	@Autowired
	private transient RoleRepository roleRepository;
	@Autowired
	private transient IInstitutionService institutionService;
	@Autowired
	private transient ISectorService sectorService;
	@Autowired
	private transient IActionService actionService;
	@Autowired
	private transient ITargetService targetService;
	@Autowired
	private transient IStrategicInstrumentService instrumentService;
	@Autowired
	private transient IActionTargetService actionTargetService;
	@Autowired
	private transient IActionPlannedService actionPlannedService;
	@Autowired
	private transient IActionBudgetService actionBudgetService;
	@Autowired
	private transient IActionExecutionService actionExecutionService;
	@Autowired
	private IStrategicInstrumentService strategicInstrumentService;
	@Autowired
	private transient IUserAccountService userAccountService;

	private int year = LocalDate.now().getYear();
	// ===== EXPORTAÇÃO XLSX — opções escolhidas no ecrã =====
	private String exportUgb = "ALL"; // ALL = todas as UGBs visíveis; senão o código da UGB
	private boolean exportPlanned = true; // folha Acções Planificadas
	private boolean exportTargets = true; // folha Metas por Acção
	private boolean exportBudgets = true; // folha Acções Orçamentais
	private boolean exportSummary = true; // folha Resumo por UGB

	private long totalInstitutions, activeInstitutions, totalSectors, activeSectors;
	private long totalProjects, totalActions, totalIndicators, totalTargets, totalActionTargets, totalInstruments;
	private BigDecimal budgetTotal = BigDecimal.ZERO;
	private BigDecimal executedTotal = BigDecimal.ZERO;
	private int executionRate;
	private String budgetChartModel, statusChartModel;
	private String userName = "", userInitials = "?";
	private String perfilLabel = "Sem perfil atribuído", perfilFuncao = "";
	private List<IndicatorBreakdown> indicatorBreakdown = new ArrayList<>();
	private List<RecentActivity> recentActivities = new ArrayList<>();
	private transient List<ActionEntity> actions;
	// Instituição do utilizador logado, resolvida como no LoggedUserBean:
	// UserAccountEntity.getInstitution_id() (Long) +
	// institutionService.findById(id)
	private transient InstitutionEntity loggedInstitution;
	private transient Set<Long> visibleActionIds = new HashSet<>();
	private transient Set<Long> visibleTargetIds = new HashSet<>();

	@PostConstruct
	public void init()
	{
		loadUser();
		loadLoggedInstitution();
		actions = filterActionsByInstitution(Objects.requireNonNullElse(actionService.findAll(), List.of()));
		loadCounters();
		loadInstitutionCounts();
		loadRecentActivities();
		loadYear();
	}

	public void onYearChange()
	{
		loadYear();
	}

	// ===== CONTROLO POR INSTITUIÇÃO — SÓ COM MÉTODOS QUE EXISTEM =====

	public boolean isAdmin()
	{
		return loggedInstitution != null && ADMIN_UGB_CODE.equals(loggedInstitution.getCode());
	}

	public boolean getAdmin()
	{
		return isAdmin();
	}

	public String getLoggedInstitutionName()
	{
		return loggedInstitution != null && loggedInstitution.getName() != null ? loggedInstitution.getName() : "";
	}

	public String getLoggedInstitutionCode()
	{
		return loggedInstitution != null && loggedInstitution.getCode() != null ? loggedInstitution.getCode() : "";
	}

	private Long getLoggedInstitutionId()
	{
		return loggedInstitution != null ? loggedInstitution.getId() : null;
	}

	private void loadLoggedInstitution()
	{
		loggedInstitution = null;
		if (userName == null || userName.isBlank() || userAccountService == null)
		{
			return;
		}
		try
		{
			// Igual ao LoggedUserBean.getLoggedUser(): tenta por email, depois por
			// username.
			// IUserAccountService.findByEmail / findByUsername devolvem
			// Optional<UserAccountEntity>.
			UserAccountEntity account = userAccountService.findByEmail(userName.trim()).orElse(null);
			if (account == null)
			{
				account = userAccountService.findByUsername(userName.trim()).orElse(null);
			}
			if (account == null || account.getInstitution_id() == null)
			{
				return;
			}
			// InstitutionEntity vem por id, como no LoggedUserBean.getInstitutionName().
			// IInstitutionService.findById devolve Optional<InstitutionEntity>.
			loggedInstitution = institutionService.findById(account.getInstitution_id()).orElse(null);
		} catch (Exception ignored)
		{
		}
	}

	private boolean isActionVisible(ActionEntity a)
	{
		if (a == null)
		{
			return false;
		}
		if (isAdmin() || loggedInstitution == null)
		{
			return true;
		}
		if (a.getUgb() == null)
		{
			return false;
		}
		if (a.getUgb().getId() != null && a.getUgb().getId().equals(getLoggedInstitutionId()))
		{
			return true;
		}
		return a.getUgb().getCode() != null && a.getUgb().getCode().equals(getLoggedInstitutionCode());
	}

	private List<ActionEntity> filterActionsByInstitution(List<ActionEntity> all)
	{
		visibleActionIds = new HashSet<>();
		List<ActionEntity> visible = new ArrayList<>();
		for (ActionEntity a : all)
		{
			if (isActionVisible(a))
			{
				visible.add(a);
				if (a.getId() != null)
				{
					visibleActionIds.add(a.getId());
				}
			}
		}
		return visible;
	}

	private void loadUser()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken))
		{
			userName = auth.getName();
			Collection<String> codes = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(a -> a.startsWith("ROLE_"))
					.map(a -> a.substring(5)).collect(Collectors.toList());
			List<RoleEntity> roles = roleRepository.findByCodeIn(codes).stream().filter(r -> Boolean.TRUE.equals(r.getActive())).collect(Collectors.toList());
			if (!roles.isEmpty())
			{
				perfilLabel = roles.stream().map(RoleEntity::getName).collect(Collectors.joining(", "));
				perfilFuncao = roles.stream().map(RoleEntity::getDescription).collect(Collectors.joining(" · "));
			}
		}
		userInitials = userName.isBlank() ? "?" : userName.substring(0, Math.min(2, userName.length())).toUpperCase();
	}

	private void loadCounters()
	{
		totalActions = actions.size();

		// Metas / Metas por Acção: só contam o que está ligado às acções visíveis (se
		// não-admin).
		// ActionTargetEntity.getAction() e .getTarget() existem — ver ficheiro colado.
		List<ActionTargetEntity> allActionTargets = Objects.requireNonNullElse(actionTargetService.findAll(), List.of());
		List<ActionTargetEntity> visibleActionTargets = new ArrayList<>();
		visibleTargetIds = new HashSet<>();
		for (ActionTargetEntity at : allActionTargets)
		{
			if (at == null)
			{
				continue;
			}
			if (!isAdmin() && loggedInstitution != null)
			{
				ActionEntity linkedAction = at.getAction();
				if (linkedAction == null || linkedAction.getId() == null || !visibleActionIds.contains(linkedAction.getId()))
				{
					continue;
				}
			}
			visibleActionTargets.add(at);
			if (at.getTarget() != null && at.getTarget().getId() != null)
			{
				visibleTargetIds.add(at.getTarget().getId());
			}
		}
		totalActionTargets = visibleActionTargets.size();

		if (isAdmin() || loggedInstitution == null)
		{
			totalTargets = size(targetService.findAll());
		} else
		{
			totalTargets = visibleTargetIds.size();
		}

		// Instrumentos estratégicos são documentos de referência (globais).
		// O gráfico "Metas por Instrumento" abaixo já é filtrado pelas metas visíveis.
		totalInstruments = size(instrumentService.findAll());
		totalIndicators = totalTargets + totalInstruments;

		indicatorBreakdown = new ArrayList<>();
		indicatorBreakdown.add(new IndicatorBreakdown(1, "Metas", totalTargets,
				isAdmin() ? "Metas registadas no sistema. É o que se quer alcançar." : "Metas ligadas às acções da tua instituição. É o que se quer alcançar.",
				"pi pi-flag", "#15803d"));
		indicatorBreakdown.add(new IndicatorBreakdown(2, "Instrumentos Estratégicos", totalInstruments, "Documentos / instrumentos que orientam as acções.",
				"pi pi-file", "#1d4ed8"));
		indicatorBreakdown.add(new IndicatorBreakdown(3, "Metas por Acção", totalActionTargets,
				"Metas que já foram ligadas a uma acção. É aqui que se mede a execução.", "pi pi-link", "#b45309"));
	}

	private void loadInstitutionCounts()
	{
		if (isAdmin() || loggedInstitution == null)
		{
			List<InstitutionEntity> institutions = institutionService.findAll();
			List<SectorEntity> sectors = sectorService.findAll();
			totalInstitutions = institutions == null ? 0 : institutions.size();
			activeInstitutions = 0;
			if (institutions != null)
			{
				for (InstitutionEntity i : institutions)
				{
					if (i != null && i.getStatus() != null && ("ACTIVE".equalsIgnoreCase(i.getStatus()) || "ACTIVO".equalsIgnoreCase(i.getStatus())))
					{
						activeInstitutions++;
					}
				}
			}
			totalSectors = sectors == null ? 0 : sectors.size();
			activeSectors = 0;
			if (sectors != null)
			{
				for (SectorEntity s : sectors)
				{
					if (s != null && Boolean.TRUE.equals(s.getActive()))
					{
						activeSectors++;
					}
				}
			}
		} else
		{
			totalInstitutions = 1;
			activeInstitutions = loggedInstitution.getStatus() != null
					&& ("ACTIVE".equalsIgnoreCase(loggedInstitution.getStatus()) || "ACTIVO".equalsIgnoreCase(loggedInstitution.getStatus())) ? 1 : 0;
			totalSectors = 0;
			activeSectors = 0;
		}
	}

	// ===== GRÁFICO — METAS POR INSTRUMENTO =====

	public String getTargetsByInstrumentLabelsJson()
	{
		Map<String, Long> data = getTargetsByInstrument();
		StringBuilder sb = new StringBuilder("[");
		boolean first = true;
		for (String name : data.keySet())
		{
			if (!first)
			{
				sb.append(",");
			}
			first = false;
			sb.append("\"").append(escapeJson(name)).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getTargetsByInstrumentDataJson()
	{
		Map<String, Long> data = getTargetsByInstrument();
		StringBuilder sb = new StringBuilder("[");
		boolean first = true;
		for (Long count : data.values())
		{
			if (!first)
			{
				sb.append(",");
			}
			first = false;
			sb.append(count == null ? 0 : count);
		}
		sb.append("]");
		return sb.toString();
	}

	private Map<String, Long> getTargetsByInstrument()
	{
		Map<String, Long> byInstrument = new LinkedHashMap<>();
		Map<Long, String> instrumentNames = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> instruments = strategicInstrumentService.findAll();
			if (instruments != null)
			{
				for (StrategicInstrumentEntity inst : instruments)
				{
					if (inst == null || inst.getId() == null)
					{
						continue;
					}
					String name = inst.getName();
					if (name == null || name.trim().isEmpty())
					{
						name = inst.getDescription();
					}
					if (name == null || name.trim().isEmpty())
					{
						name = "Instrumento " + inst.getId();
					}
					instrumentNames.put(inst.getId(), name.trim());
				}
			}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<TargetEntity> targets = targetService.findAll();
			if (targets != null)
			{
				for (TargetEntity target : targets)
				{
					if (target == null)
					{
						continue;
					}
					if (!isAdmin() && loggedInstitution != null && target.getId() != null && !visibleTargetIds.contains(target.getId()))
					{
						continue;
					}
					Long instrumentId = target.getStrategic_instrument_id() != null ? target.getStrategic_instrument_id().getId() : null;
					String name = instrumentId != null ? instrumentNames.get(instrumentId) : null;
					if (name == null || name.trim().isEmpty())
					{
						name = "Sem Instrumento";
					}
					byInstrument.put(name, byInstrument.getOrDefault(name, 0L) + 1L);
				}
			}
		} catch (Exception ignored)
		{
		}
		return byInstrument;
	}

	public String getInstitutionInstrumentChartModel()
	{
		// 1) Acção -> instrumentos (via ActionTarget)
		Map<Long, Set<String>> instrumentsByActionId = new HashMap<>();
		Map<Long, String> instrumentNames = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> instruments = strategicInstrumentService.findAll();
			if (instruments != null)
			{
				for (StrategicInstrumentEntity inst : instruments)
				{
					if (inst == null || inst.getId() == null)
					{
						continue;
					}
					String code = inst.getAcronym(); // SÓ CÓDIGOS: sigla, nunca nome/descrição. Ex.: PESOE.
					if (code == null || code.trim().isEmpty())
					{
						code = "INST-" + inst.getId();
					}
					instrumentNames.put(inst.getId(), code.trim().toUpperCase());
				}
			}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<ActionTargetEntity> actionTargets = actionTargetService.findAll();
			if (actionTargets != null)
			{
				for (ActionTargetEntity at : actionTargets)
				{
					if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
					{
						continue;
					}
					// Só instrumentos das acções visíveis (admin = todas, resto = só as suas)
					if (!visibleActionIds.contains(at.getAction().getId()))
					{
						continue;
					}
					Long instrumentId = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
					String name = instrumentId != null ? instrumentNames.get(instrumentId) : null;
					if (name == null || name.trim().isEmpty())
					{
						name = "SEM";
					}
					instrumentsByActionId.computeIfAbsent(at.getAction().getId(), k -> new HashSet<>()).add(name);
				}
			}
		} catch (Exception ignored)
		{
		}

		// 2) Agrupa por "UGB — SIGLA" (SÓ CÓDIGOS, sem nomes) e conta por estado da
		// acção.
		// actions já vem filtrado por instituição em init().
		Map<String, long[]> grouped = new LinkedHashMap<>(); // label -> [criadas, em curso, planificadas, orçamentadas, executadas]
		for (ActionEntity a : actions)
		{
			if (a == null)
			{
				continue;
			}
			String institutionCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			Set<String> names = instrumentsByActionId.get(a.getId());
			if (names == null || names.isEmpty())
			{
				names = Set.of("SEM");
			}
			for (String instrumentName : names)
			{
				// Rótulo SÓ com códigos: "UGB — SIGLA". Ex.: "35A000141 — PESOE".
				String label = institutionCode + " — " + instrumentName;
				long[] counts = grouped.computeIfAbsent(label, k -> new long[5]);
				// 5 estados pedidos: Criada, Em curso, Planificada, Orçamentada, Executada.
				// CONCLUIDO conta como Executada (como já fazia antes). ATRASADA não entra
				// em nenhuma das 5 séries — não foi pedida.
				if (a.getEstado() == ActionEstadoEnum.CRIADA)
				{
					counts[0]++;
				}
				if (a.getEstado() == ActionEstadoEnum.EM_CURSO)
				{
					counts[1]++;
				}
				if (a.getEstado() == ActionEstadoEnum.PLANIFICADA)
				{
					counts[2]++;
				}
				if (a.getEstado() == ActionEstadoEnum.ORÇAMENTADA)
				{
					counts[3]++;
				}
				if (a.getEstado() == ActionEstadoEnum.EXECUTADA || a.getEstado() == ActionEstadoEnum.CONCLUIDO)
				{
					counts[4]++;
				}
			}
		}

		// 3) JSON no mesmo formato dos outros gráficos do DashboardBean (budget/status)
		List<String> labels = new ArrayList<>(grouped.keySet());
		Collections.sort(labels);
		List<Long> criadas = new ArrayList<>();
		List<Long> emCurso = new ArrayList<>();
		List<Long> planificadas = new ArrayList<>();
		List<Long> orcamentadas = new ArrayList<>();
		List<Long> executadas = new ArrayList<>();
		for (String label : labels)
		{
			long[] counts = grouped.get(label);
			criadas.add(counts[0]);
			emCurso.add(counts[1]);
			planificadas.add(counts[2]);
			orcamentadas.add(counts[3]);
			executadas.add(counts[4]);
		}
		StringBuilder labelsJson = new StringBuilder("[");
		for (int i = 0; i < labels.size(); i++)
		{
			if (i > 0)
			{
				labelsJson.append(",");
			}
			labelsJson.append("\"").append(escapeJson(labels.get(i))).append("\"");
		}
		labelsJson.append("]");

		return """
				{"type":"bar",
				 "data":{"labels":%s,
				   "datasets":[
				     {"label":"Criadas","data":%s,"backgroundColor":"#64748b","borderRadius":6},
				     {"label":"Em curso","data":%s,"backgroundColor":"#1d4ed8","borderRadius":6},
				     {"label":"Planificadas","data":%s,"backgroundColor":"#e8b13a","borderRadius":6},
				     {"label":"Orçamentadas","data":%s,"backgroundColor":"#7c3aed","borderRadius":6},
				     {"label":"Executadas","data":%s,"backgroundColor":"#15803d","borderRadius":6}]},
				 "options":{"maintainAspectRatio":false,
				   "plugins":{"legend":{"position":"bottom"}},
				   "scales":{"y":{"beginAtZero":true,"ticks":{"precision":0}},
				             "x":{"ticks":{"maxRotation":45,"minRotation":45}}}}}
				""".formatted(labelsJson.toString(), criadas.toString(), emCurso.toString(), planificadas.toString(), orcamentadas.toString(),
				executadas.toString());
	}

	// ===== GRÁFICO — OGIVA: ACÇÕES POR INSTRUMENTO (TIPOS) =====
	// Ogiva = curva acumulada. Instrumentos ordenados do maior para o menor
	// (pelo total de acções), e as 3 linhas sobem até ao total geral.
	// Barras = quantas acções daquele tipo há em cada instrumento.
	// Linhas = acumulado até aquele instrumento (ogiva).
	// Admin: rótulo "UGB — SIGLA". Não-admin: só "SIGLA" (é só a sua instituição).
	// Uma acção ligada a vários instrumentos conta 1x em cada um — mesma regra
	// do gráfico Instituições x Instrumentos. Acção sem tipo não entra nas barras
	// nem nas ogivas (o total acumulado é Actividades + Projectos).
	public String getActionOgiveChartModel()
	{
		// 1) Acção -> instrumentos (via ActionTarget), igual ao gráfico anterior
		Map<Long, Set<String>> instrumentsByActionId = new HashMap<>();
		Map<Long, String> instrumentNames = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> instruments = strategicInstrumentService.findAll();
			if (instruments != null)
			{
				for (StrategicInstrumentEntity inst : instruments)
				{
					if (inst == null || inst.getId() == null)
					{
						continue;
					}
					String code = inst.getAcronym();
					if (code == null || code.trim().isEmpty())
					{
						code = "INST-" + inst.getId();
					}
					instrumentNames.put(inst.getId(), code.trim().toUpperCase());
				}
			}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<ActionTargetEntity> actionTargets = actionTargetService.findAll();
			if (actionTargets != null)
			{
				for (ActionTargetEntity at : actionTargets)
				{
					if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
					{
						continue;
					}
					if (!visibleActionIds.contains(at.getAction().getId()))
					{
						continue;
					}
					Long instrumentId = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
					String name = instrumentId != null ? instrumentNames.get(instrumentId) : null;
					if (name == null || name.trim().isEmpty())
					{
						name = "SEM";
					}
					instrumentsByActionId.computeIfAbsent(at.getAction().getId(), k -> new HashSet<>()).add(name);
				}
			}
		} catch (Exception ignored)
		{
		}

		// 2) Agrupa por instrumento e conta por tipo da acção
		Map<String, long[]> grouped = new LinkedHashMap<>(); // label -> [actividades, projectos]
		for (ActionEntity a : actions)
		{
			if (a == null)
			{
				continue;
			}
			String institutionCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			Set<String> names = instrumentsByActionId.get(a.getId());
			if (names == null || names.isEmpty())
			{
				names = Set.of("SEM");
			}
			for (String instrumentName : names)
			{
				String label = isAdmin() ? institutionCode + " — " + instrumentName : instrumentName;
				long[] counts = grouped.computeIfAbsent(label, k -> new long[2]);
				if (a.getType() == ActionTypeEnum.ACTIVIDADE)
				{
					counts[0]++;
				}
				if (a.getType() == ActionTypeEnum.PROJECTO)
				{
					counts[1]++;
				}
			}
		}

		// 3) Ordena do maior para o menor total — é assim que a ogiva se lê
		List<String> labels = new ArrayList<>(grouped.keySet());
		labels.sort((l1, l2) -> Long.compare(grouped.get(l2)[0] + grouped.get(l2)[1], grouped.get(l1)[0] + grouped.get(l1)[1]));
		List<Long> actividades = new ArrayList<>();
		List<Long> projectos = new ArrayList<>();
		List<Long> cumActividades = new ArrayList<>();
		List<Long> cumProjectos = new ArrayList<>();
		List<Long> cumTotal = new ArrayList<>();
		long runAct = 0, runProj = 0;
		for (String label : labels)
		{
			long[] counts = grouped.get(label);
			actividades.add(counts[0]);
			projectos.add(counts[1]);
			runAct += counts[0];
			runProj += counts[1];
			cumActividades.add(runAct);
			cumProjectos.add(runProj);
			cumTotal.add(runAct + runProj);
		}
		StringBuilder labelsJson = new StringBuilder("[");
		for (int i = 0; i < labels.size(); i++)
		{
			if (i > 0)
			{
				labelsJson.append(",");
			}
			labelsJson.append("\"").append(escapeJson(labels.get(i))).append("\"");
		}
		labelsJson.append("]");

		return """
				{"type":"bar",
				 "data":{"labels":%s,
				   "datasets":[
				     {"label":"Actividades no instrumento","type":"bar","data":%s,"backgroundColor":"#1d4ed8","borderRadius":6},
				     {"label":"Projectos no instrumento","type":"bar","data":%s,"backgroundColor":"#ea580c","borderRadius":6},
				     {"label":"Ogiva — Actividades acumuladas","type":"line","data":%s,"borderColor":"#1d4ed8","backgroundColor":"#1d4ed8","fill":false,"tension":0.3,"borderWidth":3,"pointRadius":5},
				     {"label":"Ogiva — Projectos acumulados","type":"line","data":%s,"borderColor":"#ea580c","backgroundColor":"#ea580c","fill":false,"tension":0.3,"borderWidth":3,"pointRadius":5},
				     {"label":"Ogiva — Total acumulado","type":"line","data":%s,"borderColor":"#15803d","backgroundColor":"#15803d","fill":false,"tension":0.3,"borderWidth":3,"borderDash":[6,4],"pointRadius":5}]},
				 "options":{"maintainAspectRatio":false,
				   "plugins":{"legend":{"position":"bottom"}},
				   "scales":{"y":{"beginAtZero":true,"ticks":{"precision":0}},
				             "x":{"ticks":{"maxRotation":45,"minRotation":45}}}}}
				"""
				.formatted(labelsJson.toString(), actividades.toString(), projectos.toString(), cumActividades.toString(), cumProjectos.toString(),
						cumTotal.toString());
	}

	// ===== GRÁFICO — VALORES POR UGB x INSTRUMENTO (MZN) =====
	// Labels = códigos UGB. Datasets = um par por instrumento:
	// "<Instrumento> — Planificado" e "<Instrumento> — Executado".
	// Planificado = ActionPlannedEntity.getPlannedValue() (só activos, só do ano
	// seleccionado, só das acções visíveis) via p.getAction().
	// Executado = ActionBudgetEntity.getApproved_amount() via
	// actionBudgetService.findByActionId(acção) — a mesma fonte que o
	// loadYear() já usava como executado quando não havia execuções.
	// Se uma acção tem mais de um instrumento, o valor inteiro conta em cada
	// instrumento ligado (não há repartição por instrumento no modelo).

	private Map<Long, Set<String>> getInstrumentsByActionId()
	{
		Map<Long, Set<String>> byAction = new HashMap<>();
		Map<Long, String> instrumentNames = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> instruments = strategicInstrumentService.findAll();
			if (instruments != null)
			{
				for (StrategicInstrumentEntity inst : instruments)
				{
					if (inst == null || inst.getId() == null)
					{
						continue;
					}
					String name = inst.getName();
					if (name == null || name.trim().isEmpty())
					{
						name = inst.getDescription();
					}
					if (name == null || name.trim().isEmpty())
					{
						name = "Instrumento " + inst.getId();
					}
					instrumentNames.put(inst.getId(), name.trim());
				}
			}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<ActionTargetEntity> actionTargets = actionTargetService.findAll();
			if (actionTargets != null)
			{
				for (ActionTargetEntity at : actionTargets)
				{
					if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
					{
						continue;
					}
					if (!visibleActionIds.contains(at.getAction().getId()))
					{
						continue;
					}
					Long instrumentId = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
					String name = instrumentId != null ? instrumentNames.get(instrumentId) : null;
					if (name == null || name.trim().isEmpty())
					{
						name = "Sem Instrumento";
					}
					byAction.computeIfAbsent(at.getAction().getId(), k -> new HashSet<>()).add(name);
				}
			}
		} catch (Exception ignored)
		{
		}
		return byAction;
	}

	// UGB -> instrumento -> [planificado, executado]
	private Map<String, Map<String, BigDecimal[]>> getValuesByUgbAndInstrument()
	{
		Map<String, Map<String, BigDecimal[]>> result = new TreeMap<>();
		Map<Long, Set<String>> instrumentsByAction = getInstrumentsByActionId();
		Map<Long, String> ugbByActionId = new HashMap<>();
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
			{
				continue;
			}
			String ugbCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			ugbByActionId.put(a.getId(), ugbCode);
		}
		// --- Planificado ---
		try
		{
			List<ActionPlannedEntity> plannedList = actionPlannedService.findAll();
			if (plannedList != null)
			{
				for (ActionPlannedEntity p : plannedList)
				{
					if (p == null || p.getPlannedValue() == null || !Boolean.TRUE.equals(p.getActive()))
					{
						continue;
					}
					if (p.getYear() != null && p.getYear() != year)
					{
						continue;
					}
					if (p.getAction() == null || p.getAction().getId() == null)
					{
						continue;
					}
					if (!visibleActionIds.contains(p.getAction().getId()))
					{
						continue;
					}
					String ugbCode = ugbByActionId.get(p.getAction().getId());
					if (ugbCode == null)
					{
						continue;
					}
					Set<String> names = instrumentsByAction.get(p.getAction().getId());
					if (names == null || names.isEmpty())
					{
						names = Set.of("Sem Instrumento");
					}
					for (String name : names)
					{
						BigDecimal[] vals = result.computeIfAbsent(ugbCode, k -> new TreeMap<>()).computeIfAbsent(name, k -> new BigDecimal[]
						{ BigDecimal.ZERO, BigDecimal.ZERO });
						vals[0] = vals[0].add(p.getPlannedValue());
					}
				}
			}
		} catch (Exception ignored)
		{
		}
		// --- Executado (via orçamentos aprovados da acção) ---
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
			{
				continue;
			}
			String ugbCode = ugbByActionId.get(a.getId());
			if (ugbCode == null)
			{
				continue;
			}
			BigDecimal executed = BigDecimal.ZERO;
			try
			{
				List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(a.getId());
				if (budgets != null)
				{
					for (ActionBudgetEntity b : budgets)
					{
						if (b != null && b.getApproved_amount() != null)
						{
							executed = executed.add(b.getApproved_amount());
						}
					}
				}
			} catch (Exception ignored)
			{
			}
			if (executed.signum() == 0)
			{
				continue;
			}
			Set<String> names = instrumentsByAction.get(a.getId());
			if (names == null || names.isEmpty())
			{
				names = Set.of("Sem Instrumento");
			}
			for (String name : names)
			{
				BigDecimal[] vals = result.computeIfAbsent(ugbCode, k -> new TreeMap<>()).computeIfAbsent(name, k -> new BigDecimal[]
				{ BigDecimal.ZERO, BigDecimal.ZERO });
				vals[1] = vals[1].add(executed);
			}
		}
		return result;
	}

	// ===== GRÁFICO — ACÇÕES POR VALORES PLANIFICADOS E EXECUTADOS (MZN) =====
	// NOVO: X = acções, Y = valores em MZN. Duas séries: Planificado e Executado.
	// Antes era X = UGBs e uma série por instrumento. Agora o instrumento deixa
	// de ser eixo do gráfico (continua na tabela Imprimir e no gráfico por Estado).
	// Admin: rótulo "UGB — CÓDIGO" (o código é único por UGB, pode repetir-se
	// noutra UGB). Não-admin: só "CÓDIGO" (é só a sua instituição).
	// Planificado = ActionPlanned do ano seleccionado (plannedByAction).
	// Executado = ActionBudget aprovado (executedByAction).
	// Acções sem planificado nem executado ficam fora (não ocupam o eixo X).
	// Ordenação: código da acção ascendente — ordem estável e fácil de procurar.
	public String getInstitutionValuesLabelsJson()
	{
		List<ActionEntity> list = visibleActionsWithValues();
		StringBuilder sb = new StringBuilder("[");
		boolean first = true;
		for (ActionEntity a : list)
		{
			if (!first)
			{
				sb.append(",");
			}
			first = false;
			sb.append("\"").append(escapeJson(actionValuesLabel(a))).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getInstitutionValuesDatasetsJson()
	{
		List<ActionEntity> list = visibleActionsWithValues();
		StringBuilder planned = new StringBuilder("[");
		StringBuilder executed = new StringBuilder("[");
		for (int j = 0; j < list.size(); j++)
		{
			if (j > 0)
			{
				planned.append(",");
				executed.append(",");
			}
			planned.append(plannedByAction(list.get(j).getId()).toPlainString());
			executed.append(executedByAction(list.get(j).getId()).toPlainString());
		}
		planned.append("]");
		executed.append("]");
		return "[" + "{\"label\":\"Planificado\",\"data\":" + planned
				+ ",\"borderColor\":\"#e8b13a\",\"backgroundColor\":\"#e8b13a\",\"borderWidth\":3,\"pointRadius\":5,\"tension\":0.35},"
				+ "{\"label\":\"Executado\",\"data\":" + executed
				+ ",\"borderColor\":\"#15803d\",\"backgroundColor\":\"#15803d\",\"borderWidth\":3,\"pointRadius\":5,\"tension\":0.35}]";
	}

	// Acções visíveis (admin = todas, resto = só as suas — actions já vem filtrado
	// em init()) que têm pelo menos um valor planificado ou executado.
	private List<ActionEntity> visibleActionsWithValues()
	{
		List<ActionEntity> list = new ArrayList<>();
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
			{
				continue;
			}
			if (plannedByAction(a.getId()).compareTo(BigDecimal.ZERO) == 0 && executedByAction(a.getId()).compareTo(BigDecimal.ZERO) == 0)
			{
				continue;
			}
			list.add(a);
		}
		list.sort(Comparator.comparing(a -> a.getCode() != null ? a.getCode() : "", String.CASE_INSENSITIVE_ORDER));
		return list;
	}

	private String actionValuesLabel(ActionEntity a)
	{
		String code = a.getCode() != null ? a.getCode() : "SEM-CÓDIGO";
		if (!isAdmin())
		{
			return code;
		}
		String ugb = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
		return ugb + " — " + code;
	}

	// ===== IMPRESSÃO — ACÇÕES POR UGB =====
	// Admin vê todos os UGBs; resto vê só o seu. Totais com a mesma fonte do
	// gráfico: planificado = ActionPlanned, executado = ActionBudget aprovado.

	public List<UgbActions> getActionsByUgb()
	{
		Map<String, UgbActions> byUgb = new TreeMap<>();
		Map<Long, Set<String>> instrumentsByAction = getInstrumentsByActionId();
		for (ActionEntity a : actions)
		{
			if (a == null)
			{
				continue;
			}
			String code = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			String name = a.getUgb() != null && a.getUgb().getName() != null ? a.getUgb().getName() : "";
			UgbActions group = byUgb.computeIfAbsent(code, k -> new UgbActions(code, name));
			Set<String> names = instrumentsByAction.get(a.getId());
			group.getRows()
					.add(new UgbActionRow(a.getCode(), Objects.toString(a.getDescription(), ""),
							names == null || names.isEmpty() ? "Sem Instrumento" : String.join(", ", new TreeSet<>(names)),
							a.getEstado() != null ? a.getEstado().getLabel() : "-", a.getStartDate() != null ? a.getStartDate().toString() : "-",
							plannedByAction(a.getId()), executedByAction(a.getId())));
		}
		for (UgbActions group : byUgb.values())
		{
			BigDecimal planned = BigDecimal.ZERO;
			BigDecimal executed = BigDecimal.ZERO;
			for (UgbActionRow row : group.getRows())
			{
				planned = planned.add(row.getPlanned());
				executed = executed.add(row.getExecuted());
			}
			group.setPlannedTotal(planned);
			group.setExecutedTotal(executed);
		}
		return new ArrayList<>(byUgb.values());
	}

	private BigDecimal plannedByAction(Long actionId)
	{
		if (actionId == null)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionPlannedEntity> list = actionPlannedService.findAll();
			if (list != null)
			{
				for (ActionPlannedEntity p : list)
				{
					if (p == null || p.getPlannedValue() == null || !Boolean.TRUE.equals(p.getActive()))
					{
						continue;
					}
					if (p.getYear() != null && p.getYear() != year)
					{
						continue;
					}
					if (p.getAction() == null || !actionId.equals(p.getAction().getId()))
					{
						continue;
					}
					total = total.add(p.getPlannedValue());
				}
			}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	private BigDecimal executedByAction(Long actionId)
	{
		if (actionId == null)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(actionId);
			if (budgets != null)
			{
				for (ActionBudgetEntity b : budgets)
				{
					if (b != null && b.getApproved_amount() != null)
					{
						total = total.add(b.getApproved_amount());
					}
				}
			}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public static class UgbActions implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final String ugbCode;
		private final String ugbName;
		private final List<UgbActionRow> rows = new ArrayList<>();
		private BigDecimal plannedTotal = BigDecimal.ZERO;
		private BigDecimal executedTotal = BigDecimal.ZERO;

		public UgbActions(String ugbCode, String ugbName)
		{
			this.ugbCode = ugbCode;
			this.ugbName = ugbName;
		}

		public String getUgbCode()
		{
			return ugbCode;
		}

		public String getUgbName()
		{
			return ugbName;
		}

		public List<UgbActionRow> getRows()
		{
			return rows;
		}

		public BigDecimal getPlannedTotal()
		{
			return plannedTotal;
		}

		public void setPlannedTotal(BigDecimal plannedTotal)
		{
			this.plannedTotal = plannedTotal;
		}

		public BigDecimal getExecutedTotal()
		{
			return executedTotal;
		}

		public void setExecutedTotal(BigDecimal executedTotal)
		{
			this.executedTotal = executedTotal;
		}
	}

	public static class UgbActionRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final String code;
		private final String description;
		private final String instruments;
		private final String estado;
		private final String startDate;
		private final BigDecimal planned;
		private final BigDecimal executed;

		public UgbActionRow(String code, String description, String instruments, String estado, String startDate, BigDecimal planned, BigDecimal executed)
		{
			this.code = code;
			this.description = description;
			this.instruments = instruments;
			this.estado = estado;
			this.startDate = startDate;
			this.planned = planned;
			this.executed = executed;
		}

		public String getCode()
		{
			return code;
		}

		public String getDescription()
		{
			return description;
		}

		public String getInstruments()
		{
			return instruments;
		}

		public String getEstado()
		{
			return estado;
		}

		public String getStartDate()
		{
			return startDate;
		}

		public BigDecimal getPlanned()
		{
			return planned;
		}

		public BigDecimal getExecuted()
		{
			return executed;
		}
	}

	// ===== EXPORTAÇÃO XLSX (sem POI — OOXML puro com java.util.zip) =====
	// Botão no ecrã: <p:commandButton ajax="false"
	// action="#{dashboardBean.exportXlsx}" />
	// Respeita: exportUgb (ALL ou código) + as 4 checkboxes. Admin vê todas as
	// UGBs; resto só a sua, porque tudo parte de actions / actionsByUgb já
	// filtrados.

	public String getExportUgb()
	{
		return exportUgb;
	}

	public void setExportUgb(String exportUgb)
	{
		this.exportUgb = exportUgb;
	}

	public boolean isExportPlanned()
	{
		return exportPlanned;
	}

	public void setExportPlanned(boolean exportPlanned)
	{
		this.exportPlanned = exportPlanned;
	}

	public boolean isExportTargets()
	{
		return exportTargets;
	}

	public void setExportTargets(boolean exportTargets)
	{
		this.exportTargets = exportTargets;
	}

	public boolean isExportBudgets()
	{
		return exportBudgets;
	}

	public void setExportBudgets(boolean exportBudgets)
	{
		this.exportBudgets = exportBudgets;
	}

	public boolean isExportSummary()
	{
		return exportSummary;
	}

	public void setExportSummary(boolean exportSummary)
	{
		this.exportSummary = exportSummary;
	}

	// Opções da UGB para o selectOneMenu do ecrã: ALL + códigos visíveis.
	public List<String> getExportUgbOptions()
	{
		List<String> options = new ArrayList<>();
		options.add("ALL");
		for (UgbActions g : getActionsByUgb())
		{
			if (g != null && g.getUgbCode() != null && !options.contains(g.getUgbCode()))
			{
				options.add(g.getUgbCode());
			}
		}
		return options;
	}

	private boolean exportIncludesUgb(String ugbCode)
	{
		return exportUgb == null || "ALL".equals(exportUgb) || exportUgb.equals(ugbCode);
	}

	// ===== GRÁFICO NOVO — TAXA DE EXECUÇÃO POR UGB (%) =====
	// Taxa = executado / planificado * 100, do ano seleccionado, por UGB.
	// Fonte: getActionsByUgb() — os mesmos totais do resto do dashboard
	// (planificado = ActionPlanned, executado = ActionBudget aprovado).
	// UGBs sem planificado ficam fora (taxa sem sentido). Ordem: taxa
	// decrescente — quem está a executar melhor fica primeiro.
	// Cores por barra: verde >= 75%, amarelo 40-74%, vermelho < 40%.
	public String getExecutionRateLabelsJson()
	{
		List<UgbActions> list = executionRateGroups();
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < list.size(); i++)
		{
			if (i > 0)
			{
				sb.append(",");
			}
			sb.append("\"").append(escapeJson(list.get(i).getUgbCode())).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getExecutionRateDatasetsJson()
	{
		List<UgbActions> list = executionRateGroups();
		StringBuilder data = new StringBuilder("[");
		StringBuilder colors = new StringBuilder("[");
		for (int i = 0; i < list.size(); i++)
		{
			if (i > 0)
			{
				data.append(",");
				colors.append(",");
			}
			data.append(executionRate(list.get(i)).toPlainString());
			colors.append("\"").append(executionRateColor(list.get(i))).append("\"");
		}
		data.append("]");
		colors.append("]");
		return "[{\"label\":\"Taxa de execução (%)\",\"data\":" + data + ",\"backgroundColor\":" + colors + ",\"borderWidth\":0,\"borderRadius\":6}]";
	}

	// Detalhes por UGB, na mesma ordem dos rótulos — só para o tooltip
	// mostrar "Executado X MZN de Y MZN planificado".
	public String getExecutionRateDetailsJson()
	{
		List<UgbActions> list = executionRateGroups();
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < list.size(); i++)
		{
			UgbActions g = list.get(i);
			if (i > 0)
			{
				sb.append(",");
			}
			sb.append("{\"planned\":").append(g.getPlannedTotal() != null ? g.getPlannedTotal().toPlainString() : "0");
			sb.append(",\"executed\":").append(g.getExecutedTotal() != null ? g.getExecutedTotal().toPlainString() : "0").append("}");
		}
		sb.append("]");
		return sb.toString();
	}

	private List<UgbActions> executionRateGroups()
	{
		List<UgbActions> list = new ArrayList<>();
		for (UgbActions g : getActionsByUgb())
		{
			if (g != null && g.getPlannedTotal() != null && g.getPlannedTotal().compareTo(BigDecimal.ZERO) > 0)
			{
				list.add(g);
			}
		}
		list.sort((a, c) -> executionRate(c).compareTo(executionRate(a)));
		return list;
	}

	private BigDecimal executionRate(UgbActions g)
	{
		if (g == null || g.getPlannedTotal() == null || g.getPlannedTotal().compareTo(BigDecimal.ZERO) == 0)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal executed = g.getExecutedTotal() != null ? g.getExecutedTotal() : BigDecimal.ZERO;
		return executed.multiply(new BigDecimal("100")).divide(g.getPlannedTotal(), 1, RoundingMode.HALF_UP);
	}

	private String executionRateColor(UgbActions g)
	{
		BigDecimal rate = executionRate(g);
		if (rate.compareTo(new BigDecimal("75")) >= 0)
		{
			return "#15803d";
		}
		if (rate.compareTo(new BigDecimal("40")) >= 0)
		{
			return "#e8b13a";
		}
		return "#b8452f";
	}

	// ===== EXPORTAR SÓ ACÇÕES EM EXCEL (secção Acções por UGB) =====
	// 1 folha "Acções", com as mesmas colunas que a tabela antiga da página
	// (UGB, Código, Acção, Instrumento, Estado, Início, Planificado, Executado).
	// Respeita o filtro exportUgb (ALL ou um código) e o âmbito do utilizador:
	// admin vê todas as UGBs, resto vê só a sua — porque parte de
	// getActionsByUgb(),
	// que já vem filtrado. Sem impressão, sem tabelas na página, sem checkboxes:
	// só escolher a UGB e exportar. Ano = year seleccionado no dashboard.
	public void exportActionsXlsx() throws Exception
	{
		List<List<String>> rows = new ArrayList<>();
		rows.add(List.of("UGB", "Código da Acção", "Acção", "Instrumento", "Estado", "Início", "Planificado (MZN)", "Executado (MZN)"));
		for (UgbActions g : getActionsByUgb())
		{
			if (g == null || !exportIncludesUgb(g.getUgbCode()))
			{
				continue;
			}
			for (UgbActionRow r : g.getRows())
			{
				rows.add(List.of(g.getUgbCode(), Objects.toString(r.getCode(), ""), Objects.toString(r.getDescription(), ""),
						Objects.toString(r.getInstruments(), ""), Objects.toString(r.getEstado(), ""), Objects.toString(r.getStartDate(), ""),
						r.getPlanned() != null ? r.getPlanned().toPlainString() : "0", r.getExecuted() != null ? r.getExecuted().toPlainString() : "0"));
			}
			rows.add(List.of("Total UGB " + g.getUgbCode(), "", "", "", "", "", g.getPlannedTotal() != null ? g.getPlannedTotal().toPlainString() : "0",
					g.getExecutedTotal() != null ? g.getExecutedTotal().toPlainString() : "0"));
		}
		byte[] xlsx = buildXlsx(List.of("Acções"), List.of(rows));
		FacesContext context = FacesContext.getCurrentInstance();
		ExternalContext external = context.getExternalContext();
		external.responseReset();
		external.setResponseContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		String ugbPart = exportUgb == null || "ALL".equals(exportUgb) ? "todas-UGBs" : exportUgb;
		external.setResponseHeader("Content-Disposition", "attachment; filename=\"accoes-" + ugbPart + "-" + year + ".xlsx\"");
		external.getResponseOutputStream().write(xlsx);
		context.responseComplete();
	}

	public void exportXlsx() throws Exception
	{
		// Se nenhuma folha marcada, exporta tudo (não devolve ficheiro vazio).
		boolean any = exportPlanned || exportTargets || exportBudgets || exportSummary;
		boolean planned = any ? exportPlanned : true;
		boolean targets = any ? exportTargets : true;
		boolean budgets = any ? exportBudgets : true;
		boolean summary = any ? exportSummary : true;

		List<String> sheetNames = new ArrayList<>();
		List<List<List<String>>> sheets = new ArrayList<>();

		if (summary)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Instituição", "Nº de Acções", "Planificado Total (MZN)", "Executado Total (MZN)"));
			for (UgbActions g : getActionsByUgb())
			{
				if (!exportIncludesUgb(g.getUgbCode()))
				{
					continue;
				}
				rows.add(List.of(g.getUgbCode(), g.getUgbName(), String.valueOf(g.getRows().size()), g.getPlannedTotal().toPlainString(),
						g.getExecutedTotal().toPlainString()));
			}
			sheetNames.add("Resumo por UGB");
			sheets.add(rows);
		}
		if (planned)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Código da Acção", "Acção", "Instrumento", "Estado", "Início", "Ano", "Valor Planificado (MZN)"));
			Map<Long, Set<String>> instrumentsByAction = getInstrumentsByActionId();
			Map<Long, ActionEntity> actionById = new HashMap<>();
			for (ActionEntity a : actions)
			{
				if (a != null && a.getId() != null)
				{
					actionById.put(a.getId(), a);
				}
			}
			try
			{
				List<ActionPlannedEntity> list = actionPlannedService.findAll();
				if (list != null)
				{
					for (ActionPlannedEntity p : list)
					{
						if (p == null || p.getPlannedValue() == null || !Boolean.TRUE.equals(p.getActive()))
						{
							continue;
						}
						if (p.getYear() != null && p.getYear() != year)
						{
							continue;
						}
						if (p.getAction() == null || p.getAction().getId() == null)
						{
							continue;
						}
						ActionEntity a = actionById.get(p.getAction().getId());
						if (a == null)
						{
							continue;
						}
						String ugbCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
						if (!exportIncludesUgb(ugbCode))
						{
							continue;
						}
						Set<String> names = instrumentsByAction.get(a.getId());
						String instruments = names == null || names.isEmpty() ? "Sem Instrumento" : String.join(", ", new TreeSet<>(names));
						rows.add(List.of(ugbCode, Objects.toString(a.getCode(), ""), Objects.toString(a.getDescription(), ""), instruments,
								a.getEstado() != null ? a.getEstado().getLabel() : "-", a.getStartDate() != null ? a.getStartDate().toString() : "-",
								p.getYear() != null ? String.valueOf(p.getYear()) : String.valueOf(year), p.getPlannedValue().toPlainString()));
					}
				}
			} catch (Exception ignored)
			{
			}
			sheetNames.add("Accoes Planificadas");
			sheets.add(rows);
		}
		if (targets)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Código da Acção", "Acção", "Meta", "Instrumento"));
			Map<Long, String> instrumentNames = new HashMap<>();
			try
			{
				List<StrategicInstrumentEntity> instruments = strategicInstrumentService.findAll();
				if (instruments != null)
				{
					for (StrategicInstrumentEntity inst : instruments)
					{
						if (inst != null && inst.getId() != null)
						{
							String n = inst.getName();
							if (n == null || n.trim().isEmpty())
							{
								n = inst.getDescription();
							}
							instrumentNames.put(inst.getId(), n != null ? n.trim() : "Instrumento " + inst.getId());
						}
					}
				}
			} catch (Exception ignored)
			{
			}
			Map<Long, ActionEntity> actionById = new HashMap<>();
			for (ActionEntity a : actions)
			{
				if (a != null && a.getId() != null)
				{
					actionById.put(a.getId(), a);
				}
			}
			try
			{
				List<ActionTargetEntity> list = actionTargetService.findAll();
				if (list != null)
				{
					for (ActionTargetEntity at : list)
					{
						if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
						{
							continue;
						}
						ActionEntity a = actionById.get(at.getAction().getId());
						if (a == null)
						{
							continue;
						}
						String ugbCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
						if (!exportIncludesUgb(ugbCode))
						{
							continue;
						}
						Long instrumentId = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
						String instrument = instrumentId != null ? instrumentNames.get(instrumentId) : null;
						if (instrument == null || instrument.trim().isEmpty())
						{
							instrument = "Sem Instrumento";
						}
						rows.add(List.of(ugbCode, Objects.toString(a.getCode(), ""), Objects.toString(a.getDescription(), ""),
								Objects.toString(at.getTarget().getDescription(), ""), instrument));
					}
				}
			} catch (Exception ignored)
			{
			}
			sheetNames.add("Metas por Accao");
			sheets.add(rows);
		}
		if (budgets)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Código da Acção", "Acção", "Estado", "Valor Aprovado (MZN)"));
			for (ActionEntity a : actions)
			{
				if (a == null || a.getId() == null)
				{
					continue;
				}
				String ugbCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
				if (!exportIncludesUgb(ugbCode))
				{
					continue;
				}
				try
				{
					List<ActionBudgetEntity> budgetsList = actionBudgetService.findByActionId(a.getId());
					if (budgetsList == null)
					{
						continue;
					}
					for (ActionBudgetEntity b : budgetsList)
					{
						if (b == null || b.getApproved_amount() == null)
						{
							continue;
						}
						rows.add(List.of(ugbCode, Objects.toString(a.getCode(), ""), Objects.toString(a.getDescription(), ""),
								a.getEstado() != null ? a.getEstado().getLabel() : "-", b.getApproved_amount().toPlainString()));
					}
				} catch (Exception ignored)
				{
				}
			}
			sheetNames.add("Accoes Orçamentais");
			sheets.add(rows);
		}

		byte[] xlsx = buildXlsx(sheetNames, sheets);
		FacesContext context = FacesContext.getCurrentInstance();
		ExternalContext external = context.getExternalContext();
		external.responseReset();
		external.setResponseContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		String ugbPart = exportUgb == null || "ALL".equals(exportUgb) ? "todas-UGBs" : exportUgb;
		external.setResponseHeader("Content-Disposition", "attachment; filename=\"accoes-" + ugbPart + "-" + year + ".xlsx\"");
		external.getResponseOutputStream().write(xlsx);
		context.responseComplete();
	}

	// --- OOXML mínimo: workbook + 1 worksheet por folha, strings inline ---
	private byte[] buildXlsx(List<String> sheetNames, List<List<List<String>>> sheets) throws Exception
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(out))
		{
			putZip(zip, "[Content_Types].xml",
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
							+ sheetOverrides(sheetNames) + "</Types>");
			putZip(zip, "_rels/.rels",
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
			StringBuilder wb = new StringBuilder(
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>");
			for (int i = 0; i < sheetNames.size(); i++)
			{
				wb.append("<sheet name=\"").append(xmlEscape(sheetNames.get(i))).append("\" sheetId=\"").append(i + 1).append("\" r:id=\"rId").append(i + 1)
						.append("\"/>");
			}
			wb.append("</sheets></workbook>");
			putZip(zip, "xl/workbook.xml", wb.toString());
			StringBuilder rels = new StringBuilder(
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
			for (int i = 0; i < sheetNames.size(); i++)
			{
				rels.append("<Relationship Id=\"rId").append(i + 1)
						.append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
						.append(i + 1).append(".xml\"/>");
			}
			rels.append("</Relationships>");
			putZip(zip, "xl/_rels/workbook.xml.rels", rels.toString());
			for (int i = 0; i < sheets.size(); i++)
			{
				putZip(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", sheetXml(sheets.get(i)));
			}
			putZip(zip, "xl/styles.xml",
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><fonts><font><b/></font><font/></fonts><fills><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF15803D\"/><bgColor rgb=\"FF15803D\"/></patternFill></fill></fills><borders><border/></borders><cellStyleXfs><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs><xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" applyFont=\"1\" applyFill=\"1\"/><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellXfs><cellStyles><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>");
		}
		return out.toByteArray();
	}

	private String sheetOverrides(List<String> sheetNames)
	{
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < sheetNames.size(); i++)
		{
			sb.append("<Override PartName=\"/xl/worksheets/sheet").append(i + 1)
					.append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
		}
		return sb.toString();
	}

	private String sheetXml(List<List<String>> rows)
	{
		StringBuilder sb = new StringBuilder(
				"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
		for (int r = 0; r < rows.size(); r++)
		{
			sb.append("<row r=\"").append(r + 1).append("\">");
			List<String> row = rows.get(r);
			for (int c = 0; c < row.size(); c++)
			{
				String col = columnName(c);
				sb.append("<c r=\"").append(col).append(r + 1).append("\" t=\"inlineStr\"");
				if (r == 0)
				{
					sb.append(" s=\"0\"");
				}
				sb.append("><is><t>").append(xmlEscape(row.get(c) != null ? row.get(c) : "")).append("</t></is></c>");
			}
			sb.append("</row>");
		}
		sb.append("</sheetData></worksheet>");
		return sb.toString();
	}

	private String columnName(int index)
	{
		StringBuilder sb = new StringBuilder();
		int n = index + 1;
		while (n > 0)
		{
			n--;
			sb.insert(0, (char) ('A' + n % 26));
			n /= 26;
		}
		return sb.toString();
	}

	private void putZip(ZipOutputStream zip, String name, String content) throws Exception
	{
		zip.putNextEntry(new ZipEntry(name));
		zip.write(content.getBytes(StandardCharsets.UTF_8));
		zip.closeEntry();
	}

	private String xmlEscape(String value)
	{
		if (value == null)
		{
			return "";
		}
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	private String escapeJson(String value)
	{
		if (value == null)
		{
			return "";
		}
		return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
	}

	private static long size(Collection<?> c)
	{
		return c == null ? 0 : c.size();
	}

	private void loadRecentActivities()
	{
		recentActivities = new ArrayList<>();
		actions.stream().sorted(Comparator.comparingLong((ActionEntity a) -> a.getId() == null ? 0 : a.getId()).reversed()).limit(7).forEach(
				a -> recentActivities.add(new RecentActivity((a.getCode() != null ? a.getCode() + " - " : "") + Objects.toString(a.getDescription(), ""),
						a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-",
						a.getStartDate() != null ? a.getStartDate().toString() : "-", a.getEstado() != null ? a.getEstado().getLabel() : "-")));
	}

	private void loadYear()
	{
		// ATENÇÃO — PARTE AINDA NÃO FILTRADA POR INSTITUIÇÃO:
		// Para filtrar o orçamento/execução por instituição é preciso saber como
		// ActionPlannedEntity e ActionExecutionEntity ligam à acção.
		// Não adivinhei os getters. Cola esses 2 ficheiros e eu filtro aqui,
		// sem reflection e sem inventar nada.
		// Até lá, este método ficou EXACTAMENTE como estava no teu ficheiro.
		BigDecimal totalPlanned = BigDecimal.ZERO;
		List<ActionPlannedEntity> plannedList = actionPlannedService.findAll();
		if (plannedList != null)
		{
			for (ActionPlannedEntity p : plannedList)
			{
				if (p.getPlannedValue() != null && Boolean.TRUE.equals(p.getActive()) && p.getYear() != null && p.getYear() == year)
				{
					// Própria instituição: só soma o planificado das acções visíveis.
					// Admin (35A000141) vê tudo — visibleActionIds tem todas as acções.
					if (p.getAction() != null && p.getAction().getId() != null && !visibleActionIds.contains(p.getAction().getId()))
						continue;
					totalPlanned = totalPlanned.add(p.getPlannedValue());
				}
			}
		}
		double[] planned = new double[4];
		Arrays.fill(planned, totalPlanned.doubleValue() / 4);

		double[] executed = new double[4];
		BigDecimal totalExecuted = BigDecimal.ZERO;
		List<ActionExecutionEntity> executions;
		if (!isAdmin() && loggedInstitution != null)
		{
			// Não-admin: não usar a lista global de execuções — não dá para atribuir
			// cada execução à instituição. Fica vazio e cai no fallback abaixo, que
			// soma os valores aprovados só das acções visíveis (própria instituição).
			executions = List.of();
		} else
		{
			try
			{
				executions = actionExecutionService.findAll();
			} catch (Exception ignored)
			{
				executions = null;
			}
		}

		if (executions != null && !executions.isEmpty())
		{
			for (ActionExecutionEntity e : executions)
			{
				if (e == null || e.getExecuted_amount() == null)
					continue;
				LocalDate date = e.getPeriod_start() != null ? e.getPeriod_start() : e.getPeriod_end();
				Integer execYear = null;
				if (e.getFiscal_year() != null && e.getFiscal_year().getYear() != null)
					execYear = e.getFiscal_year().getYear();
				else if (date != null)
					execYear = date.getYear();
				if (execYear != null && execYear != year)
					continue;
				totalExecuted = totalExecuted.add(e.getExecuted_amount());
				executed[quarter(date)] += e.getExecuted_amount().doubleValue();
			}
		} else
		{
			for (ActionEntity a : actions)
			{
				if (a.getId() == null || (a.getEstado() != ActionEstadoEnum.EXECUTADA && a.getEstado() != ActionEstadoEnum.CONCLUIDO))
					continue;
				List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(a.getId());
				if (budgets == null)
					continue;
				for (ActionBudgetEntity b : budgets)
				{
					if (b == null || b.getApproved_amount() == null)
						continue;
					totalExecuted = totalExecuted.add(b.getApproved_amount());
					executed[quarter(a.getEndDate() != null ? a.getEndDate() : a.getStartDate())] += b.getApproved_amount().doubleValue();
				}
			}
		}

		budgetTotal = totalPlanned;
		executedTotal = totalExecuted;
		executionRate = totalPlanned.signum() > 0 ? (int) Math.round(totalExecuted.doubleValue() * 100 / totalPlanned.doubleValue()) : 0;

		budgetChartModel = """
				{"type":"bar",
				 "data":{"labels":["T1","T2","T3","T4"],
				   "datasets":[
				     {"label":"Planificado","data":%s,"backgroundColor":"#a7d3b4","borderRadius":6},
				     {"label":"Executado","data":%s,"backgroundColor":"#15803d","borderRadius":6}]},
				 "options":{"maintainAspectRatio":false,
				   "plugins":{"legend":{"position":"bottom"}},
				   "scales":{"y":{"beginAtZero":true}}}}
				""".formatted(Arrays.toString(planned), Arrays.toString(executed));

		Map<ActionEstadoEnum, Long> count = actions.stream().filter(a -> a.getEstado() != null)
				.collect(Collectors.groupingBy(ActionEntity::getEstado, Collectors.counting()));

		statusChartModel = """
				{"type":"doughnut",
				 "data":{"labels":["Criada","Em curso","Planificada","Atrasada","Concluído","Orçamentada","Executado"],
				   "datasets":[{"data":[%d,%d,%d,%d,%d,%d,%d],
				     "backgroundColor":["#9ca3af","#2d6a9f","#e8b13a","#b8452f","#15803d","#6366f1","#0f766e"],
				     "borderWidth":2}]},
				 "options":{"maintainAspectRatio":false,"cutout":"62%%",
				   "plugins":{"legend":{"position":"bottom"}}}}
				""".formatted(count.getOrDefault(ActionEstadoEnum.CRIADA, 0L), count.getOrDefault(ActionEstadoEnum.EM_CURSO, 0L),
				count.getOrDefault(ActionEstadoEnum.PLANIFICADA, 0L), count.getOrDefault(ActionEstadoEnum.ATRASADA, 0L),
				count.getOrDefault(ActionEstadoEnum.CONCLUIDO, 0L), count.getOrDefault(ActionEstadoEnum.ORÇAMENTADA, 0L),
				count.getOrDefault(ActionEstadoEnum.EXECUTADA, 0L));
	}

	private static int quarter(LocalDate date)
	{
		return date == null ? 0 : (date.getMonthValue() - 1) / 3;
	}

	public int getYearElapsed()
	{
		LocalDate today = LocalDate.now();
		if (year != today.getYear())
			return year < today.getYear() ? 100 : 0;
		return today.getDayOfYear() * 100 / today.lengthOfYear();
	}

	public String getPaceText()
	{
		if (budgetTotal.signum() == 0)
			return "Sem orçamento planificado para " + year + ".";
		int gap = executionRate - getYearElapsed();
		String base = "Decorreu " + getYearElapsed() + "% do ano. A execução está ";
		if (gap == 0)
			return base + "em linha com o calendário.";
		return base + Math.abs(gap) + " pontos " + (gap > 0 ? "acima" : "abaixo") + " do calendário.";
	}

	public List<Integer> getAvailableYears()
	{
		int current = LocalDate.now().getYear();
		return List.of(current - 2, current - 1, current);
	}

	public void setYear(int year)
	{
		this.year = year;
	}

	public int getYear()
	{
		return year;
	}

	public long getTotalInstitutions()
	{
		return totalInstitutions;
	}

	public long getActiveInstitutions()
	{
		return activeInstitutions;
	}

	public long getTotalSectors()
	{
		return totalSectors;
	}

	public long getActiveSectors()
	{
		return activeSectors;
	}

	public long getTotalProjects()
	{
		return totalProjects;
	}

	public long getTotalActions()
	{
		return totalActions;
	}

	public long getTotalIndicators()
	{
		return totalIndicators;
	}

	public long getTotalTargets()
	{
		return totalTargets;
	}

	public long getTotalActionTargets()
	{
		return totalActionTargets;
	}

	public long getTotalInstruments()
	{
		return totalInstruments;
	}

	public BigDecimal getBudgetTotal()
	{
		return budgetTotal;
	}

	public BigDecimal getExecutedTotal()
	{
		return executedTotal;
	}

	public int getExecutionRate()
	{
		return executionRate;
	}

	public String getBudgetChartModel()
	{
		return budgetChartModel;
	}

	public String getStatusChartModel()
	{
		return statusChartModel;
	}

	public List<RecentActivity> getRecentActivities()
	{
		return recentActivities;
	}

	public List<IndicatorBreakdown> getIndicatorBreakdown()
	{
		return indicatorBreakdown;
	}

	public String getUserName()
	{
		return userName;
	}

	public String getUserInitials()
	{
		return userInitials;
	}

	public String getPerfilLabel()
	{
		return perfilLabel;
	}

	public String getPerfilFuncao()
	{
		return perfilFuncao;
	}

	public static class RecentActivity implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final String title;
		private final String institution;
		private final String date;
		private final String status;

		public RecentActivity(String title, String institution, String date, String status)
		{
			this.title = title;
			this.institution = institution;
			this.date = date;
			this.status = status;
		}

		public String getTitle()
		{
			return title;
		}

		public String getInstitution()
		{
			return institution;
		}

		public String getDate()
		{
			return date;
		}

		public String getStatus()
		{
			return status;
		}
	}

	public static class IndicatorBreakdown implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final int rank;
		private final String name;
		private final long count;
		private final String description;
		private final String icon;
		private final String color;

		public IndicatorBreakdown(int rank, String name, long count, String description, String icon, String color)
		{
			this.rank = rank;
			this.name = name;
			this.count = count;
			this.description = description;
			this.icon = icon;
			this.color = color;
		}

		public int getRank()
		{
			return rank;
		}

		public String getName()
		{
			return name;
		}

		public long getCount()
		{
			return count;
		}

		public String getDescription()
		{
			return description;
		}

		public String getIcon()
		{
			return icon;
		}

		public String getColor()
		{
			return color;
		}
	}
}
