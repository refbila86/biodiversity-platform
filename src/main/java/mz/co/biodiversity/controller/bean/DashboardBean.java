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
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.ISectorService;

@Component("dashboardBean")
@RequestScope
public class DashboardBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private static final boolean DEMO_DATA = true;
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
		} else if (DEMO_DATA)
		{
			userName = "demo@biodiversity.org";
			perfilLabel = "Administrador";
			perfilFuncao = "Gere configuração, contas, listas e parâmetros";
		}
		userInitials = userName.isBlank() ? "?" : userName.substring(0, Math.min(2, userName.length())).toUpperCase();
	}

	public void onYearChange()
	{
		loadYear();
	}

	private void loadCounters()
	{
		if (DEMO_DATA)
		{
			totalProjects = 42;
			totalActions = 127;
			totalIndicators = 64;
			return;
		}
		// TODO: projects, actions, indicators
	}

	// ---------- Dados reais: instituições e sectores ----------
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

	private void loadRecentActivities()
	{
		recentActivities = new ArrayList<>();
		if (DEMO_DATA)
		{
			recentActivities.add(new RecentActivity("Mapeamento de áreas de mangal", "MITADER", "10/11/2026", "Ongoing"));
			recentActivities.add(new RecentActivity("Revisão do plano de financiamento NBSAP", "BIOFUND", "08/11/2026", "Completed"));
			recentActivities.add(new RecentActivity("Formação de fiscais comunitários", "ANAC", "05/11/2026", "Ongoing"));
			recentActivities.add(new RecentActivity("Inventário de espécies marinhas", "IIP", "29/10/2026", "Planned"));
			recentActivities.add(new RecentActivity("Relatório semestral de execução", "MEF", "21/10/2026", "Completed"));
			recentActivities.add(new RecentActivity("Actualização de indicadores de biodiversidade", "UEM", "15/10/2026", "Delayed"));
			recentActivities.add(new RecentActivity("Monitoria do Parque Nacional do Limpopo", "ANAC", "02/10/2026", "Ongoing"));
			return;
		}
		// TODO: recentActivities = activityService.findRecent(20)
	}

	private void loadYear()
	{
		double[] planned =
		{ 0, 0, 0, 0 };
		double[] executed =
		{ 0, 0, 0, 0 };
		long completed = 0, ongoing = 0, planning = 0, delayed = 0;

		if (DEMO_DATA)
		{
			int shift = LocalDate.now().getYear() - year;
			planned = new double[]
			{ 4_200_000, 5_100_000, 4_800_000, 6_000_000 };
			executed = new double[]
			{ 3_900_000 - shift * 300_000, 4_300_000 - shift * 250_000, 3_100_000 - shift * 200_000, 1_800_000 };
			completed = 58 - shift * 6L;
			ongoing = 41;
			planning = 20;
			delayed = 8;
		}

		double plannedSum = Arrays.stream(planned).sum();
		double executedSum = Arrays.stream(executed).sum();
		budgetTotal = BigDecimal.valueOf(plannedSum);
		executedTotal = BigDecimal.valueOf(executedSum);
		executionRate = plannedSum > 0 ? (int) Math.min(100, Math.round(executedSum * 100 / plannedSum)) : 0;

		budgetChartModel = """
				{"type":"bar",
				 "data":{"labels":["Q1","Q2","Q3","Q4"],
				   "datasets":[
				     {"label":"Planned","data":%s,"backgroundColor":"#a7d3b4","borderRadius":6},
				     {"label":"Executed","data":%s,"backgroundColor":"#15803d","borderRadius":6}]},
				 "options":{"maintainAspectRatio":false,
				   "plugins":{"legend":{"position":"bottom"}},
				   "scales":{"y":{"beginAtZero":true}}}}
				""".formatted(Arrays.toString(planned), Arrays.toString(executed));

		statusChartModel = """
				{"type":"doughnut",
				 "data":{"labels":["Completed","Ongoing","Planned","Delayed"],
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

	// ---------- Getters / setters ----------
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