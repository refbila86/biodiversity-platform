package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.ISectorService;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import mz.co.biodiversity.service.ITargetService;

@Component("dashboardBean")
@RequestScope
public class DashboardBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final int MAX_SECTORS_IN_CHART = 8;

	private int year = LocalDate.now().getYear();

	private long totalInstitutions;
	private long activeInstitutions;
	private long totalSectors;
	private long activeSectors;
	private long totalProjects;
	private long totalActions;
	private long totalIndicators;
	private long totalTargets;
	private long totalActionTargets;
	private long totalInstruments;

	private BigDecimal budgetTotal = BigDecimal.ZERO;
	private BigDecimal executedTotal = BigDecimal.ZERO;
	private int executionRate;

	private String budgetChartModel;
	private String statusChartModel;
	private String sectorChartModel = "{}";

	private List<RecentActivity> recentActivities = new ArrayList<>();

	@Autowired
	private transient RoleRepository roleRepository;
	@Autowired
	private transient IInstitutionService institutionService;
	@Autowired
	private transient ISectorService sectorService;
	@Autowired
	private transient IProgramService programService;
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

	private String userName = "";
	private String userInitials = "?";
	private String perfilLabel = "Sem perfil atribuído";
	private String perfilFuncao = "";

	@PostConstruct
	public void init()
	{
		loadUser();
		loadCounters();
		loadInstitutionsAndSectors();
		loadRecentActivities();
		loadYear();
	}

	private void loadUser()
	{
		org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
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

	public void onYearChange()
	{
		loadYear();
	}

	// ---------- DADOS REAIS: projectos, acções, metas, instrumentos, indicadores
	// ----------
	private void loadCounters()
	{
//		// PROJECTOS = PROGRAMAS
//		var programs = programService.findAll(year);
//		totalProjects = programs == null ? 0 : programs.size();

		// ACÇÕES
		var actions = actionService.findAll();
		totalActions = actions == null ? 0 : actions.size();

		// METAS
		var targets = targetService.findAll();
		totalTargets = targets == null ? 0 : targets.size();

		// METAS POR ACÇÃO = associações Acção <-> Meta (action_target)
		var actionTargets = actionTargetService.findAll();
		totalActionTargets = actionTargets == null ? 0 : actionTargets.size();

		// INSTRUMENTOS ESTRATÉGICOS
		var instruments = instrumentService.findAll();
		totalInstruments = instruments == null ? 0 : instruments.size();

		// INDICADORES = Metas + Instrumentos
		totalIndicators = totalTargets + totalInstruments;
	}

	private void loadInstitutionsAndSectors()
	{
		List<SectorEntity> sectors = sectorService.findAll();
		List<InstitutionEntity> institutions = institutionService.findAll();

		totalSectors = sectors.size();
		activeSectors = sectors.stream().filter(s -> Boolean.TRUE.equals(s.getActive())).count();

		Map<Long, String> labels = new LinkedHashMap<>();
		for (SectorEntity s : sectors)
		{
			labels.put(s.getId(), sectorLabel(s));
		}

		totalInstitutions = institutions.size();
		activeInstitutions = institutions.stream().filter(i -> isActiveStatus(i.getStatus())).count();

		Map<String, Long> bySector = new LinkedHashMap<>();
		for (InstitutionEntity i : institutions)
		{
			String label = labels.getOrDefault(i.getSector_id(), "Sem sector");
			bySector.merge(label, 1L, Long::sum);
		}

		List<Map.Entry<String, Long>> top = bySector.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed())
				.limit(MAX_SECTORS_IN_CHART).collect(Collectors.toList());

		sectorChartModel = buildSectorChart(top);
	}

	private static String sectorLabel(SectorEntity s)
	{
		if (s.getName() != null && !s.getName().isBlank())
			return s.getName().trim();
		if (s.getDescription() != null && !s.getDescription().isBlank())
			return s.getDescription().trim();
		return s.getCode();
	}

	private static boolean isActiveStatus(String status)
	{
		return status != null && ("ACTIVE".equalsIgnoreCase(status) || "ACTIVO".equalsIgnoreCase(status));
	}

	private String buildSectorChart(List<Map.Entry<String, Long>> top)
	{
		List<String> labels = top.stream().map(Map.Entry::getKey).collect(Collectors.toList());
		List<Long> values = top.stream().map(Map.Entry::getValue).collect(Collectors.toList());

		Map<String, Object> dataset = new LinkedHashMap<>();
		dataset.put("label", "Instituições");
		dataset.put("data", values);
		dataset.put("backgroundColor", "#15803d");
		dataset.put("borderRadius", 6);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("labels", labels);
		data.put("datasets", List.of(dataset));

		Map<String, Object> options = new LinkedHashMap<>();
		options.put("indexAxis", "y");
		options.put("maintainAspectRatio", false);
		options.put("plugins", Map.of("legend", Map.of("display", false)));
		options.put("scales", Map.of("x", Map.of("beginAtZero", true, "ticks", Map.of("precision", 0))));

		Map<String, Object> root = new LinkedHashMap<>();
		root.put("type", "bar");
		root.put("data", data);
		root.put("options", options);

		try
		{
			return MAPPER.writeValueAsString(root);
		} catch (JsonProcessingException e)
		{
			return "{}";
		}
	}

	// ---------- ACTIVIDADES RECENTES REAIS: últimas Acções ----------
	private void loadRecentActivities()
	{
		recentActivities = new ArrayList<>();
		List<ActionEntity> actions = actionService.findAll();
		if (actions == null)
		{
			return;
		}
		actions.stream().sorted((a, b) -> Long.compare(b.getId() == null ? 0 : b.getId(), a.getId() == null ? 0 : a.getId())).limit(7)
				.forEach(a -> recentActivities
						.add(new RecentActivity((a.getCode() != null ? a.getCode() + " - " : "") + (a.getDescription() != null ? a.getDescription() : ""),
								a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-",
								a.getStartDate() != null ? a.getStartDate().toString() : "-", a.getStatus() != null ? a.getStatus() : "-")));
	}

	// ---------- ORÇAMENTO + STATUS REAIS ----------
	private void loadYear()
	{
		double[] planned =
		{ 0, 0, 0, 0 };
		double[] executed =
		{ 0, 0, 0, 0 };
		long completed = 0, ongoing = 0, planning = 0, delayed = 0;

		// ORÇAMENTO PLANIFICADO: soma dos valores planificados (action_planned)
		// do ano seleccionado, apenas registos activos
		BigDecimal total = BigDecimal.ZERO;
		List<ActionPlannedEntity> plannedList = actionPlannedService.findAll();
		if (plannedList != null)
		{
			for (ActionPlannedEntity p : plannedList)
			{
				if (p.getPlannedValue() != null && Boolean.TRUE.equals(p.getActive()) && p.getYear() != null && p.getYear() == year)
				{
					total = total.add(p.getPlannedValue());
				}
			}
		}
		double totalDouble = total.doubleValue();
		for (int i = 0; i < 4; i++)
		{
			planned[i] = totalDouble / 4.0;
			executed[i] = 0;
		}

		// STATUS: conta as Acções reais
		List<ActionEntity> actions = actionService.findAll();
		if (actions != null)
		{
			for (ActionEntity a : actions)
			{
				String s = a.getStatus() == null ? "" : a.getStatus().toUpperCase();
				if ("ACTIVE".equals(s) || "ACTIVO".equals(s))
				{
					ongoing++;
				} else if ("COMPLETED".equals(s) || "CONCLUIDO".equals(s) || "CONCLUÍDO".equals(s))
				{
					completed++;
				} else if ("PLANNED".equals(s) || "PLANIFICADO".equals(s))
				{
					planning++;
				} else
				{
					delayed++;
				}
			}
		}

		double plannedSum = Arrays.stream(planned).sum();
		double executedSum = Arrays.stream(executed).sum();
		budgetTotal = total;
		executedTotal = BigDecimal.valueOf(executedSum);
		executionRate = plannedSum > 0 ? (int) Math.min(100, Math.round(executedSum * 100 / plannedSum)) : 0;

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

		statusChartModel = """
				{"type":"doughnut",
				 "data":{"labels":["Concluídas","Em curso","Planificadas","Atrasadas"],
				   "datasets":[{"data":[%d,%d,%d,%d],
				     "backgroundColor":["#15803d","#2d6a9f","#e8b13a","#b8452f"],
				     "borderWidth":2}]},
				 "options":{"maintainAspectRatio":false,"cutout":"62%%",
				   "plugins":{"legend":{"position":"bottom"}}}}
				""".formatted(completed, ongoing, planning, delayed);
	}

	public List<Integer> getAvailableYears()
	{
		int current = LocalDate.now().getYear();
		return List.of(current - 2, current - 1, current);
	}

	public int getYear()
	{
		return year;
	}

	public void setYear(int year)
	{
		this.year = year;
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

	public String getSectorChartModel()
	{
		return sectorChartModel;
	}

	public List<RecentActivity> getRecentActivities()
	{
		return recentActivities;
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
}