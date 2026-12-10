package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import mz.co.biodiversity.model.entity.*;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.*;

@Component("dashboardBean")
@RequestScope
public class DashboardBean implements Serializable
{
	private static final long serialVersionUID = 1L;
	private static final ObjectMapper MAPPER = new ObjectMapper();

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

	private int year = LocalDate.now().getYear();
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

	@PostConstruct
	public void init()
	{
		actions = Objects.requireNonNullElse(actionService.findAll(), List.of());
		loadUser();
		loadCounters();
		loadInstitutionCounts();
		loadRecentActivities();
		loadYear();
	}

	public void onYearChange()
	{
		loadYear();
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
		totalTargets = size(targetService.findAll());
		totalActionTargets = size(actionTargetService.findAll());
		totalInstruments = size(instrumentService.findAll());
		totalIndicators = totalTargets + totalInstruments;

		// Indicadores utilizados — cada tipo no seu bloco
		indicatorBreakdown = new ArrayList<>();
		indicatorBreakdown
				.add(new IndicatorBreakdown(1, "Metas", totalTargets, "Metas registadas no sistema. É o que se quer alcançar.", "pi pi-flag", "#15803d"));
		indicatorBreakdown.add(new IndicatorBreakdown(2, "Instrumentos Estratégicos", totalInstruments, "Documentos / instrumentos que orientam as acções.",
				"pi pi-file", "#1d4ed8"));
		indicatorBreakdown.add(new IndicatorBreakdown(3, "Metas por Acção", totalActionTargets,
				"Metas que já foram ligadas a uma acção. É aqui que se mede a execução.", "pi pi-link", "#b45309"));
	}

	// ===== AQUI ESTAVA O ERRO: este método faltava, por isso Instituições ficava a
	// 0 =====
	private void loadInstitutionCounts()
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

		// 1. id do instrumento -> nome do instrumento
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

		// 2. Conta as metas por instrumento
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
					Long instrumentId = target.getStrategic_instrument_id().getId();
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
		BigDecimal totalPlanned = BigDecimal.ZERO;
		List<ActionPlannedEntity> plannedList = actionPlannedService.findAll();
		if (plannedList != null)
		{
			for (ActionPlannedEntity p : plannedList)
			{
				if (p.getPlannedValue() != null && Boolean.TRUE.equals(p.getActive()) && p.getYear() != null && p.getYear() == year)
					totalPlanned = totalPlanned.add(p.getPlannedValue());
			}
		}
		double[] planned = new double[4];
		Arrays.fill(planned, totalPlanned.doubleValue() / 4);

		double[] executed = new double[4];
		BigDecimal totalExecuted = BigDecimal.ZERO;
		List<ActionExecutionEntity> executions;
		try
		{
			executions = actionExecutionService.findAll();
		} catch (Exception ignored)
		{
			executions = null;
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