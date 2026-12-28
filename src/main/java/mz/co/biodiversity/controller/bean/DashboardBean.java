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
import mz.co.biodiversity.model.entity.CurrencyEntity;
import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.ProgramResultIndicatorEntity;
import mz.co.biodiversity.model.entity.ResultIndicatorEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.IActionBudgetService;
import mz.co.biodiversity.service.IActionExecutionService;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.ICurrencyService;
import mz.co.biodiversity.service.IImpactIndicatorService;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IPillarImpactIndicatorService;
import mz.co.biodiversity.service.IProductIndicatorService;
import mz.co.biodiversity.service.IProgramResultIndicatorService;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.IResultIndicatorService;
import mz.co.biodiversity.service.ISectorService;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import mz.co.biodiversity.service.ISubprogramProductIndicatorService;
import mz.co.biodiversity.service.ISubprogramService;
import mz.co.biodiversity.service.ITargetService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("dashboardBean")
@RequestScope
public class DashboardBean implements Serializable
{
	private static final long serialVersionUID = 1L;
	private static final ObjectMapper MAPPER = new ObjectMapper();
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
	@Autowired
	private transient IImpactIndicatorService impactIndicatorService;
	@Autowired
	private transient IResultIndicatorService resultIndicatorService;
	@Autowired
	private transient IProductIndicatorService productIndicatorService;
	@Autowired
	private transient IProgramService programService;
	@Autowired
	private transient ISubprogramService subprogramService;
	@Autowired
	private transient IProgramResultIndicatorService programResultIndicatorService;
	@Autowired
	private transient ISubprogramProductIndicatorService subprogramProductIndicatorService;
	@Autowired
	private transient IPillarImpactIndicatorService pillarImpactIndicatorService;
	@Autowired
	private ICurrencyService currencyService;
	private int year = LocalDate.now().getYear();
	private String exportUgb = "ALL";
	private boolean exportPlanned = true, exportTargets = true, exportBudgets = true, exportSummary = true;
	private long totalInstitutions, activeInstitutions, totalSectors, activeSectors;
	private long totalProjects, totalActions, totalIndicators, totalTargets, totalActionTargets, totalInstruments;
	private BigDecimal budgetTotal = BigDecimal.ZERO, executedTotal = BigDecimal.ZERO;
	private int executionRate;
	private String budgetChartModel, statusChartModel;
	private String userName = "", userInitials = "?";
	private String perfilLabel = "Sem perfil atribuído", perfilFuncao = "";
	private List<IndicatorBreakdown> indicatorBreakdown = new ArrayList<>();
	private List<RecentActivity> recentActivities = new ArrayList<>();
	private transient List<ActionEntity> actions;

	private String selectedProvinceCode;
	private String selectedProvinceName;
	private List<ActionEntity> selectedProvinceActions = new ArrayList<>();
	private transient InstitutionEntity loggedInstitution;
	private transient Set<Long> visibleActionIds = new HashSet<>(), visibleTargetIds = new HashSet<>();
	private List<IndicatorRelationRow> impactIndicatorRelations = new ArrayList<>(), resultIndicatorRelations = new ArrayList<>(),
			productIndicatorRelations = new ArrayList<>();
	private int biodiversityActionCount = 0;
	private BigDecimal biodiversityTotalValue = BigDecimal.ZERO;
	private BigDecimal normalTotalValue = BigDecimal.ZERO;
	private BigDecimal totalApprovedValue = BigDecimal.ZERO;
	private BigDecimal remainingApprovedTotalValue = BigDecimal.ZERO;
	private double biodiversityActionPercentage = 0, biodiversityValuePercentage = 0, normalValuePercentage = 0;
	private List<BiodiversityByUgbRow> biodiversityByUgb = new ArrayList<>();
	private Set<Long> biodiversityActionIds = new HashSet<>();
	private Map<String, BigDecimal> totalApprovedByUgb = new LinkedHashMap<>();
	private Map<String, BigDecimal> biodiversityValueByUgb = new LinkedHashMap<>();
	private Map<Long, BigDecimal> approvedByAction = new HashMap<>();
	private Map<Long, BigDecimal> biodiversityApprovedByAction = new HashMap<>();
	private Map<Long, BigDecimal> remainingApprovedByAction = new HashMap<>();
	private BigDecimal bioPublicBiodiversityValue = BigDecimal.ZERO;
	private BigDecimal bioPublicNormalValue = BigDecimal.ZERO;
	private BigDecimal bioPrivateBiodiversityValue = BigDecimal.ZERO;
	private BigDecimal bioPrivateNormalValue = BigDecimal.ZERO;
	private int bioPublicBiodiversityCount = 0;
	private int bioPublicNormalCount = 0;
	private int bioPrivateBiodiversityCount = 0;
	private int bioPrivateNormalCount = 0;
	private List<BiodiversityByTypeRow> biodiversityByInstitutionType = new ArrayList<>();
	private List<AbrangenciaActionRow> abrangenciaActionRows = new ArrayList<>();
	private List<AbrangenciaRow> actionsByAbrangencia = new ArrayList<>();

	public List<AbrangenciaRow> getActionsByAbrangencia()
	{
		return actionsByAbrangencia;
	}

	public String getActionsByAbrangenciaLabelsJson()
	{
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < actionsByAbrangencia.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append("\"").append(escapeJson(actionsByAbrangencia.get(i).getAbrangenciaLabel())).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByAbrangenciaBioCountJson()
	{
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < actionsByAbrangencia.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(actionsByAbrangencia.get(i).getBiodiversityCount());
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByAbrangenciaNormalCountJson()
	{
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < actionsByAbrangencia.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(actionsByAbrangencia.get(i).getNormalCount());
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByAbrangenciaBioValueJson()
	{
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < actionsByAbrangencia.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(actionsByAbrangencia.get(i).getBiodiversityValue() != null ? actionsByAbrangencia.get(i).getBiodiversityValue().toPlainString() : "0");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByAbrangenciaNormalValueJson()
	{
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < actionsByAbrangencia.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(actionsByAbrangencia.get(i).getNormalValue() != null ? actionsByAbrangencia.get(i).getNormalValue().toPlainString() : "0");
		}
		sb.append("]");
		return sb.toString();
	}

	public static class AbrangenciaRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String abrangenciaLabel;
		private int totalCount, biodiversityCount, normalCount;
		private BigDecimal biodiversityValue = BigDecimal.ZERO;
		private BigDecimal normalValue = BigDecimal.ZERO;
		private BigDecimal totalValue = BigDecimal.ZERO;

		public String getAbrangenciaLabel()
		{
			return abrangenciaLabel;
		}

		public void setAbrangenciaLabel(String v)
		{
			abrangenciaLabel = v;
		}

		public int getTotalCount()
		{
			return totalCount;
		}

		public void setTotalCount(int v)
		{
			totalCount = v;
		}

		public int getBiodiversityCount()
		{
			return biodiversityCount;
		}

		public void setBiodiversityCount(int v)
		{
			biodiversityCount = v;
		}

		public int getNormalCount()
		{
			return normalCount;
		}

		public void setNormalCount(int v)
		{
			normalCount = v;
		}

		public BigDecimal getBiodiversityValue()
		{
			return biodiversityValue;
		}

		public void setBiodiversityValue(BigDecimal v)
		{
			biodiversityValue = v;
		}

		public BigDecimal getNormalValue()
		{
			return normalValue;
		}

		public void setNormalValue(BigDecimal v)
		{
			normalValue = v;
		}

		public BigDecimal getTotalValue()
		{
			return totalValue;
		}

		public void setTotalValue(BigDecimal v)
		{
			totalValue = v;
		}
	}

	private void loadActionsByAbrangencia()
	{
		actionsByAbrangencia = new ArrayList<>();
		if (actions == null)
			return;
		Map<String, AbrangenciaRow> by = new LinkedHashMap<>();
		Map<String, Set<Long>> bioIdsBy = new HashMap<>();
		Map<String, Set<Long>> allIdsBy = new HashMap<>();
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
				continue;
			String key = normalizeAbrangencia(a.getAbrangencia());
			String label = abrangenciaLabel(key);
			AbrangenciaRow row = by.computeIfAbsent(key, k ->
			{
				AbrangenciaRow r = new AbrangenciaRow();
				r.setAbrangenciaLabel(label);
				return r;
			});
			allIdsBy.computeIfAbsent(key, k -> new HashSet<>()).add(a.getId());
			BigDecimal approved = approvedByAction.getOrDefault(a.getId(), BigDecimal.ZERO);
			BigDecimal bio = biodiversityApprovedByAction.getOrDefault(a.getId(), BigDecimal.ZERO);
			BigDecimal normal = approved.subtract(bio);
			if (normal.compareTo(BigDecimal.ZERO) < 0)
				normal = BigDecimal.ZERO;
			row.setTotalValue(row.getTotalValue().add(approved));
			row.setBiodiversityValue(row.getBiodiversityValue().add(bio));
			row.setNormalValue(row.getNormalValue().add(normal));
			boolean isBio = biodiversityActionIds != null && biodiversityActionIds.contains(a.getId());
			if (isBio)
				bioIdsBy.computeIfAbsent(key, k -> new HashSet<>()).add(a.getId());
		}
		for (Map.Entry<String, AbrangenciaRow> e : by.entrySet())
		{
			AbrangenciaRow row = e.getValue();
			int total = allIdsBy.getOrDefault(e.getKey(), Collections.emptySet()).size();
			int bioCount = bioIdsBy.getOrDefault(e.getKey(), Collections.emptySet()).size();
			row.setTotalCount(total);
			row.setBiodiversityCount(bioCount);
			row.setNormalCount(Math.max(0, total - bioCount));
		}
		List<String> order = List.of("CENTRAL", "PROVINCIAL", "DISTRITAL", "SEM_ABRANGENCIA");
		List<AbrangenciaRow> sorted = new ArrayList<>();
		for (String k : order)
			if (by.containsKey(k))
				sorted.add(by.get(k));
		for (Map.Entry<String, AbrangenciaRow> e : by.entrySet())
			if (!order.contains(e.getKey()))
				sorted.add(e.getValue());
		actionsByAbrangencia = sorted;
	}

	private static String normalizeAbrangencia(Object v)
	{
		if (v == null)
			return "SEM_ABRANGENCIA";
		String s = String.valueOf(v).trim().toUpperCase();
		if (s.isEmpty())
			return "SEM_ABRANGENCIA";
		return s;
	}

	private static String abrangenciaLabel(String key)
	{
		if ("CENTRAL".equals(key))
			return "Central";
		if ("PROVINCIAL".equals(key))
			return "Provincial";
		if ("DISTRITAL".equals(key))
			return "Distrital";
		if ("SEM_ABRANGENCIA".equals(key))
			return "Sem Abrangência";
		return key;
	}

	public BigDecimal getBioPublicBiodiversityValue()
	{
		return bioPublicBiodiversityValue != null ? bioPublicBiodiversityValue : BigDecimal.ZERO;
	}

	public BigDecimal getBioPublicNormalValue()
	{
		return bioPublicNormalValue != null ? bioPublicNormalValue : BigDecimal.ZERO;
	}

	public BigDecimal getBioPrivateBiodiversityValue()
	{
		return bioPrivateBiodiversityValue != null ? bioPrivateBiodiversityValue : BigDecimal.ZERO;
	}

	public BigDecimal getBioPrivateNormalValue()
	{
		return bioPrivateNormalValue != null ? bioPrivateNormalValue : BigDecimal.ZERO;
	}

	public int getBioPublicBiodiversityCount()
	{
		return bioPublicBiodiversityCount;
	}

	public int getBioPublicNormalCount()
	{
		return bioPublicNormalCount;
	}

	public int getBioPrivateBiodiversityCount()
	{
		return bioPrivateBiodiversityCount;
	}

	public int getBioPrivateNormalCount()
	{
		return bioPrivateNormalCount;
	}

	public List<BiodiversityByTypeRow> getBiodiversityByInstitutionType()
	{
		return biodiversityByInstitutionType;
	}

	public double getBiodiversityPublicValuePercentage()
	{
		if (biodiversityTotalValue == null || biodiversityTotalValue.compareTo(BigDecimal.ZERO) == 0)
			return 0;
		return bioPublicBiodiversityValue.multiply(BigDecimal.valueOf(100)).divide(biodiversityTotalValue, 1, RoundingMode.HALF_UP).doubleValue();
	}

	public double getBiodiversityPrivateValuePercentage()
	{
		if (biodiversityTotalValue == null || biodiversityTotalValue.compareTo(BigDecimal.ZERO) == 0)
			return 0;
		return bioPrivateBiodiversityValue.multiply(BigDecimal.valueOf(100)).divide(biodiversityTotalValue, 1, RoundingMode.HALF_UP).doubleValue();
	}

	public int getBiodiversityPublicActionCount()
	{
		return bioPublicBiodiversityCount;
	}

	public int getBiodiversityPrivateActionCount()
	{
		return bioPrivateBiodiversityCount;
	}

	public BigDecimal getBiodiversityPublicValue()
	{
		return getBioPublicBiodiversityValue();
	}

	public BigDecimal getBiodiversityPrivateValue()
	{
		return getBioPrivateBiodiversityValue();
	}

	public String getBiodiversityPublicPrivateLabelsJson()
	{
		return "[\"Pública\", \"Privada\"]";
	}

	public String getBiodiversityPublicPrivateBioDataJson()
	{
		return "[" + getBioPublicBiodiversityValue().toPlainString() + "," + getBioPrivateBiodiversityValue().toPlainString() + "]";
	}

	public String getBiodiversityPublicPrivateNormalDataJson()
	{
		return "[" + getBioPublicNormalValue().toPlainString() + "," + getBioPrivateNormalValue().toPlainString() + "]";
	}

	public String getBiodiversityPublicPrivateBioCountJson()
	{
		return "[" + bioPublicBiodiversityCount + "," + bioPrivateBiodiversityCount + "]";
	}

	public String getBiodiversityPublicPrivateNormalCountJson()
	{
		return "[" + bioPublicNormalCount + "," + bioPrivateNormalCount + "]";
	}

	public int getBiodiversityActionCount()
	{
		return biodiversityActionCount;
	}

	public BigDecimal getBiodiversityTotalValue()
	{
		return biodiversityTotalValue;
	}

	public BigDecimal getNormalTotalValue()
	{
		return normalTotalValue;
	}

	public BigDecimal getTotalApprovedValue()
	{
		return totalApprovedValue;
	}

	public double getBiodiversityActionPercentage()
	{
		return biodiversityActionPercentage;
	}

	public double getBiodiversityValuePercentage()
	{
		return biodiversityValuePercentage;
	}

	public double getNormalValuePercentage()
	{
		return normalValuePercentage;
	}

	public List<BiodiversityByUgbRow> getBiodiversityByUgb()
	{
		return biodiversityByUgb;
	}

	public Set<Long> getBiodiversityActionIds()
	{
		return biodiversityActionIds;
	}

	public BigDecimal getUsdExchangeRate()
	{
		try
		{
			for (CurrencyEntity c : currencyService.findAllOrdered())
			{
				if (c != null && c.getSymbol() != null && "USD".equalsIgnoreCase(c.getSymbol().trim()) && c.getExchangeRate() != null
						&& BigDecimal.ZERO.compareTo(c.getExchangeRate()) < 0)
					return c.getExchangeRate();
			}
		} catch (Exception e)
		{
		}
		return BigDecimal.ZERO;
	}

	private BigDecimal toUsd(BigDecimal v)
	{
		BigDecimal r = getUsdExchangeRate();
		if (v == null || BigDecimal.ZERO.compareTo(r) == 0)
			return BigDecimal.ZERO;
		return v.divide(r, 2, RoundingMode.HALF_UP);
	}

	public long getNormalActionsCount()
	{
		long n = totalActions - biodiversityActionCount;
		return n < 0 ? 0 : n;
	}

	public String getActionsTypeLabelsJson()
	{
		return "[\"Ações Normais\", \"Ações de Biodiversidade\"]";
	}

	public String getActionsTypeDataJson()
	{
		return "[" + getNormalActionsCount() + ", " + biodiversityActionCount + "]";
	}

	public double getNormalActionsPercentage()
	{
		if (totalActions <= 0)
			return 0;
		return Math.round((getNormalActionsCount() * 100.0 / totalActions) * 10.0) / 10.0;
	}

	public String getActionsTypeChartModel()
	{
		return "{\"type\":\"doughnut\",\"data\":{\"labels\":[\"Ações Normais\",\"Ações de Biodiversidade\"],\"datasets\":[{\"data\":[%d,%d],\"backgroundColor\":[\"#f2b705\",\"#0f5c40\"],\"borderColor\":\"#fff\",\"borderWidth\":2}]},\"options\":{\"maintainAspectRatio\":false,\"cutout\":\"62%%\",\"plugins\":{\"legend\":{\"position\":\"bottom\"}}}}"
				.formatted(getNormalActionsCount(), biodiversityActionCount);
	}

	public String getActionsTypeValueDataJson()
	{
		return "[" + normalTotalValue.toPlainString() + ", " + biodiversityTotalValue.toPlainString() + "]";
	}

	public String getActionsTypeValueChartModel()
	{
		return "{\"type\":\"doughnut\",\"data\":{\"labels\":[\"Valores Normais (MZN)\",\"Valores Biodiversidade (MZN)\"],\"datasets\":[{\"data\":[%s,%s],\"backgroundColor\":[\"#f2b705\",\"#0f5c40\"],\"borderColor\":\"#fff\",\"borderWidth\":2}]},\"options\":{\"maintainAspectRatio\":false,\"cutout\":\"62%%\",\"plugins\":{\"legend\":{\"position\":\"bottom\"}}}}"
				.formatted(normalTotalValue.toPlainString(), biodiversityTotalValue.toPlainString());
	}

	private Map<String, Long> getTotalActionsByUgbCode()
	{
		Map<String, Long> m = new TreeMap<>();
		if (actions == null)
			return m;
		for (ActionEntity a : actions)
		{
			if (a == null)
				continue;
			String c = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			m.put(c, m.getOrDefault(c, 0L) + 1L);
		}
		return m;
	}

	private Map<String, Long> getBiodiversityActionsByUgbCode()
	{
		Map<String, Long> m = new TreeMap<>();
		if (biodiversityByUgb == null)
			return m;
		for (BiodiversityByUgbRow r : biodiversityByUgb)
		{
			if (r == null || r.getUgbCode() == null)
				continue;
			m.put(r.getUgbCode(), (long) r.getActionCount());
		}
		return m;
	}

	public String getActionsByUgbTypeLabelsJson()
	{
		Map<String, Long> t = getTotalActionsByUgbCode();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (String c : t.keySet())
		{
			if (!f)
				sb.append(",");
			f = false;
			sb.append("\"").append(escapeJson(c)).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByUgbNormalDataJson()
	{
		Map<String, Long> t = getTotalActionsByUgbCode();
		Map<String, Long> b = getBiodiversityActionsByUgbCode();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (Map.Entry<String, Long> e : t.entrySet())
		{
			if (!f)
				sb.append(",");
			f = false;
			long bio = b.getOrDefault(e.getKey(), 0L);
			long n = e.getValue() - bio;
			sb.append(n < 0 ? 0 : n);
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByUgbBiodiversityDataJson()
	{
		Map<String, Long> t = getTotalActionsByUgbCode();
		Map<String, Long> b = getBiodiversityActionsByUgbCode();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (String c : t.keySet())
		{
			if (!f)
				sb.append(",");
			f = false;
			sb.append(b.getOrDefault(c, 0L));
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByUgbTypeChartModel()
	{
		return "{\"type\":\"bar\",\"data\":{\"labels\":%s,\"datasets\":[{\"label\":\"Ações Normais\",\"data\":%s,\"backgroundColor\":\"#f2b705\",\"borderRadius\":6},{\"label\":\"Ações de Biodiversidade\",\"data\":%s,\"backgroundColor\":\"#0f5c40\",\"borderRadius\":6}]},\"options\":{\"maintainAspectRatio\":false,\"plugins\":{\"legend\":{\"position\":\"bottom\"}},\"scales\":{\"x\":{\"stacked\":true,\"ticks\":{\"maxRotation\":45,\"minRotation\":45}},\"y\":{\"stacked\":true,\"beginAtZero\":true,\"ticks\":{\"precision\":0}}}}}"
				.formatted(getActionsByUgbTypeLabelsJson(), getActionsByUgbNormalDataJson(), getActionsByUgbBiodiversityDataJson());
	}

	public String getActionsByUgbValueChartModel()
	{
		return "{\"type\":\"bar\",\"data\":{\"labels\":%s,\"datasets\":[{\"label\":\"Somatorio - Accoes Normais (MZN)\",\"data\":%s,\"backgroundColor\":\"#f2b705\",\"borderRadius\":6},{\"label\":\"Somatorio - Accoes de Biodiversidade (MZN)\",\"data\":%s,\"backgroundColor\":\"#0f5c40\",\"borderRadius\":6}]},\"options\":{\"maintainAspectRatio\":false,\"plugins\":{\"legend\":{\"position\":\"bottom\"}},\"scales\":{\"x\":{\"stacked\":true,\"ticks\":{\"maxRotation\":45,\"minRotation\":45}},\"y\":{\"stacked\":true,\"beginAtZero\":true,\"title\":{\"display\":true,\"text\":\"Somatorio (MZN)\"}}}}}"
				.formatted(getActionsByUgbTypeLabelsJson(), getActionsByUgbValueNormalDataJson(), getActionsByUgbValueBiodiversityDataJson());
	}

	public BigDecimal getApprovedTotal()
	{
		return totalApprovedValue != null ? totalApprovedValue : BigDecimal.ZERO;
	}

	public BigDecimal approvedValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		return approvedByAction.getOrDefault(item.getId(), BigDecimal.ZERO);
	}

	public BigDecimal remainingApprovedValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		return remainingApprovedByAction.getOrDefault(item.getId(), BigDecimal.ZERO);
	}

	public BigDecimal getRemainingApprovedTotal()
	{
		return remainingApprovedTotalValue != null ? remainingApprovedTotalValue : BigDecimal.ZERO;
	}

	public String getActionsByUgbValueNormalDataJson()
	{
		Map<String, Long> t = getTotalActionsByUgbCode();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (String c : t.keySet())
		{
			if (!f)
				sb.append(",");
			f = false;
			BigDecimal tot = totalApprovedByUgb.getOrDefault(c, BigDecimal.ZERO);
			BigDecimal bio = biodiversityValueByUgb.getOrDefault(c, BigDecimal.ZERO);
			BigDecimal n = tot.subtract(bio);
			sb.append(n.compareTo(BigDecimal.ZERO) < 0 ? "0" : n.toPlainString());
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByUgbValueBiodiversityDataJson()
	{
		Map<String, Long> t = getTotalActionsByUgbCode();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (String c : t.keySet())
		{
			if (!f)
				sb.append(",");
			f = false;
			sb.append(biodiversityValueByUgb.getOrDefault(c, BigDecimal.ZERO).toPlainString());
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByStateLabelsJson()
	{
		return "[\"Criada\",\"Em curso\",\"Planificada\",\"Atrasada\",\"Concluído\",\"Orçamentada\",\"Executada\"]";
	}

	private int stateIndex(ActionEstadoEnum e)
	{
		if (e == null)
			return -1;
		switch (e)
		{
		case CRIADA:
			return 0;
		case EM_CURSO:
			return 1;
		case PLANIFICADA:
			return 2;
		case ATRASADA:
			return 3;
		case CONCLUIDO:
			return 4;
		case ORÇAMENTADA:
			return 5;
		case EXECUTADA:
			return 6;
		default:
			return -1;
		}
	}

	private long[] countByState(boolean bioFlag)
	{
		long[] c = new long[7];
		if (actions == null)
			return c;
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null || a.getEstado() == null)
				continue;
			boolean isBio = biodiversityActionIds != null && biodiversityActionIds.contains(a.getId());
			if (isBio != bioFlag)
				continue;
			int i = stateIndex(a.getEstado());
			if (i >= 0)
				c[i]++;
		}
		return c;
	}

	private BigDecimal[] valueByState(boolean bioFlag)
	{
		BigDecimal[] v = new BigDecimal[7];
		Arrays.fill(v, BigDecimal.ZERO);
		if (actions == null)
			return v;
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null || a.getEstado() == null)
				continue;
			boolean isBio = biodiversityActionIds != null && biodiversityActionIds.contains(a.getId());
			if (isBio != bioFlag)
				continue;
			int i = stateIndex(a.getEstado());
			if (i < 0)
				continue;
			BigDecimal amt = bioFlag ? biodiversityApprovedByAction.getOrDefault(a.getId(), BigDecimal.ZERO)
					: approvedByAction.getOrDefault(a.getId(), BigDecimal.ZERO).subtract(biodiversityApprovedByAction.getOrDefault(a.getId(), BigDecimal.ZERO));
			if (amt.compareTo(BigDecimal.ZERO) < 0)
				amt = BigDecimal.ZERO;
			v[i] = v[i].add(amt);
		}
		return v;
	}

	public String getActionsByStateNormalDataJson()
	{
		return Arrays.toString(countByState(false));
	}

	public String getActionsByStateBiodiversityDataJson()
	{
		return Arrays.toString(countByState(true));
	}

	public String getActionsByStateValueNormalDataJson()
	{
		BigDecimal[] v = valueByState(false);
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < v.length; i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(v[i].toPlainString());
		}
		sb.append("]");
		return sb.toString();
	}

	public String getActionsByStateValueBiodiversityDataJson()
	{
		BigDecimal[] v = valueByState(true);
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < v.length; i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(v[i].toPlainString());
		}
		sb.append("]");
		return sb.toString();
	}

	public BigDecimal getBudgetTotalUsd()
	{
		return toUsd(getBudgetTotal());
	}

	public BigDecimal getExecutedTotalUsd()
	{
		return toUsd(getExecutedTotal());
	}

	public BigDecimal getRemainingUsd()
	{
		BigDecimal b = getBudgetTotal() != null ? getBudgetTotal() : BigDecimal.ZERO;
		BigDecimal e = getExecutedTotal() != null ? getExecutedTotal() : BigDecimal.ZERO;
		return toUsd(b.subtract(e));
	}

	public static class BiodiversityByUgbRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String ugbCode, ugbName;
		private int actionCount, totalActions;
		private double actionPercentage, valuePercentage;
		private BigDecimal value = BigDecimal.ZERO, totalValue = BigDecimal.ZERO;

		public String getUgbCode()
		{
			return ugbCode;
		}

		public void setUgbCode(String v)
		{
			ugbCode = v;
		}

		public String getUgbName()
		{
			return ugbName;
		}

		public void setUgbName(String v)
		{
			ugbName = v;
		}

		public int getActionCount()
		{
			return actionCount;
		}

		public void setActionCount(int v)
		{
			actionCount = v;
		}

		public int getTotalActions()
		{
			return totalActions;
		}

		public void setTotalActions(int v)
		{
			totalActions = v;
		}

		public double getActionPercentage()
		{
			return actionPercentage;
		}

		public void setActionPercentage(double v)
		{
			actionPercentage = v;
		}

		public BigDecimal getValue()
		{
			return value;
		}

		public void setValue(BigDecimal v)
		{
			value = v;
		}

		public double getValuePercentage()
		{
			return valuePercentage;
		}

		public void setValuePercentage(double v)
		{
			valuePercentage = v;
		}

		public BigDecimal getTotalValue()
		{
			return totalValue;
		}

		public void setTotalValue(BigDecimal v)
		{
			totalValue = v;
		}
	}

	public static class BiodiversityByTypeRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String typeLabel;
		private int actionCount;
		private int normalActionCount;
		private BigDecimal value = BigDecimal.ZERO;
		private BigDecimal normalValue = BigDecimal.ZERO;
		private double valuePercentage;

		public String getTypeLabel()
		{
			return typeLabel;
		}

		public void setTypeLabel(String v)
		{
			typeLabel = v;
		}

		public int getActionCount()
		{
			return actionCount;
		}

		public void setActionCount(int v)
		{
			actionCount = v;
		}

		public int getNormalActionCount()
		{
			return normalActionCount;
		}

		public void setNormalActionCount(int v)
		{
			normalActionCount = v;
		}

		public BigDecimal getValue()
		{
			return value;
		}

		public void setValue(BigDecimal v)
		{
			value = v;
		}

		public BigDecimal getNormalValue()
		{
			return normalValue;
		}

		public void setNormalValue(BigDecimal v)
		{
			normalValue = v;
		}

		public double getValuePercentage()
		{
			return valuePercentage;
		}

		public void setValuePercentage(double v)
		{
			valuePercentage = v;
		}
	}

	@PostConstruct
	public void init()
	{
		try
		{
			loadUser();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadLoggedInstitution();
		} catch (Exception ignored)
		{
		}
		try
		{
			actions = filterActionsByInstitution(Objects.requireNonNullElse(actionService.findAll(), List.of()));
		} catch (Exception ignored)
		{
			actions = new ArrayList<>();
		}
		try
		{
			loadCounters();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadInstitutionCounts();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadRecentActivities();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadYear();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadIndicatorRelations();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadBiodiversityStats();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadActionsByAbrangencia();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadAbrangenciaActionRows();
		} catch (Exception ignored)
		{
		}
	}

	public void onYearChange()
	{
		try
		{
			loadYear();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadIndicatorRelations();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadBiodiversityStats();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadActionsByAbrangencia();
		} catch (Exception ignored)
		{
		}
		try
		{
			loadAbrangenciaActionRows();
		} catch (Exception ignored)
		{
		}
	}

	private void loadBiodiversityStats()
	{
		biodiversityActionCount = 0;
		biodiversityTotalValue = BigDecimal.ZERO;
		normalTotalValue = BigDecimal.ZERO;
		totalApprovedValue = BigDecimal.ZERO;
		remainingApprovedTotalValue = BigDecimal.ZERO;
		biodiversityActionPercentage = 0;
		biodiversityValuePercentage = 0;
		normalValuePercentage = 0;
		biodiversityByUgb = new ArrayList<>();
		biodiversityActionIds = new HashSet<>();
		totalApprovedByUgb = new LinkedHashMap<>();
		biodiversityValueByUgb = new LinkedHashMap<>();
		approvedByAction = new HashMap<>();
		biodiversityApprovedByAction = new HashMap<>();
		remainingApprovedByAction = new HashMap<>();
		bioPublicBiodiversityValue = BigDecimal.ZERO;
		bioPublicNormalValue = BigDecimal.ZERO;
		bioPrivateBiodiversityValue = BigDecimal.ZERO;
		bioPrivateNormalValue = BigDecimal.ZERO;
		bioPublicBiodiversityCount = 0;
		bioPublicNormalCount = 0;
		bioPrivateBiodiversityCount = 0;
		bioPrivateNormalCount = 0;
		biodiversityByInstitutionType = new ArrayList<>();
		if (actions == null || actionBudgetService == null)
			return;
		Set<Long> biodiversityActionIdsLocal = new HashSet<>();
		Map<String, BiodiversityByUgbRow> byUgb = new LinkedHashMap<>();
		Map<String, Set<Long>> totalActionsByUgb = new HashMap<>();
		Map<String, BigDecimal> totalValueByUgb = new HashMap<>();
		Map<String, Set<Long>> biodiversityIdsByUgb = new HashMap<>();
		Set<Long> pubAllIds = new HashSet<>();
		Set<Long> privAllIds = new HashSet<>();
		Set<Long> pubBioIds = new HashSet<>();
		Set<Long> privBioIds = new HashSet<>();
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
				continue;
			String ugbCode = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			String ugbName = a.getUgb() != null && a.getUgb().getName() != null ? a.getUgb().getName() : "";
			totalActionsByUgb.computeIfAbsent(ugbCode, k -> new HashSet<>()).add(a.getId());
			List<ActionBudgetEntity> budgets = null;
			try
			{
				budgets = actionBudgetService.findByActionId(a.getId());
			} catch (Exception ignored)
			{
				continue;
			}
			if (budgets == null)
				continue;
			boolean isPublic = a.getUgb() != null && Boolean.TRUE.equals(a.getUgb().getPublic_entity());
			if (isPublic)
				pubAllIds.add(a.getId());
			else
				privAllIds.add(a.getId());
			for (ActionBudgetEntity b : budgets)
			{
				if (b == null || b.getApproved_amount() == null)
					continue;
				approvedByAction.merge(a.getId(), b.getApproved_amount(), BigDecimal::add);
				totalValueByUgb.merge(ugbCode, b.getApproved_amount(), BigDecimal::add);
				BigDecimal rem = b.getRemaining_approved_amount() != null ? b.getRemaining_approved_amount() : b.getApproved_amount();
				remainingApprovedByAction.merge(a.getId(), rem, BigDecimal::add);
				remainingApprovedTotalValue = remainingApprovedTotalValue.add(rem);
				if (Boolean.TRUE.equals(b.getBiodiversity()))
				{
					BigDecimal bioAmount = b.getBiodiversity_amount() != null ? b.getBiodiversity_amount() : BigDecimal.ZERO;
					BigDecimal normalPart = b.getApproved_amount().subtract(bioAmount);
					if (normalPart.compareTo(BigDecimal.ZERO) < 0)
						normalPart = BigDecimal.ZERO;
					biodiversityActionIdsLocal.add(a.getId());
					biodiversityApprovedByAction.merge(a.getId(), bioAmount, BigDecimal::add);
					biodiversityIdsByUgb.computeIfAbsent(ugbCode, k -> new HashSet<>()).add(a.getId());
					biodiversityTotalValue = biodiversityTotalValue.add(bioAmount);
					BiodiversityByUgbRow row = byUgb.computeIfAbsent(ugbCode, k ->
					{
						BiodiversityByUgbRow r = new BiodiversityByUgbRow();
						r.setUgbCode(ugbCode);
						r.setUgbName(ugbName);
						return r;
					});
					row.setValue(row.getValue().add(bioAmount));
					if (isPublic)
					{
						pubBioIds.add(a.getId());
						bioPublicBiodiversityValue = bioPublicBiodiversityValue.add(bioAmount);
						bioPublicNormalValue = bioPublicNormalValue.add(normalPart);
					} else
					{
						privBioIds.add(a.getId());
						bioPrivateBiodiversityValue = bioPrivateBiodiversityValue.add(bioAmount);
						bioPrivateNormalValue = bioPrivateNormalValue.add(normalPart);
					}
				} else
				{
					if (isPublic)
						bioPublicNormalValue = bioPublicNormalValue.add(b.getApproved_amount());
					else
						bioPrivateNormalValue = bioPrivateNormalValue.add(b.getApproved_amount());
				}
			}
		}
		biodiversityActionCount = biodiversityActionIdsLocal.size();
		if (totalActions > 0)
			biodiversityActionPercentage = (biodiversityActionCount * 100.0) / totalActions;
		if (budgetTotal != null && budgetTotal.compareTo(BigDecimal.ZERO) > 0)
			biodiversityValuePercentage = biodiversityTotalValue.multiply(BigDecimal.valueOf(100)).divide(budgetTotal, 1, RoundingMode.HALF_UP).doubleValue();
		for (Map.Entry<String, BiodiversityByUgbRow> e : byUgb.entrySet())
		{
			BiodiversityByUgbRow row = e.getValue();
			int total = totalActionsByUgb.getOrDefault(e.getKey(), Collections.emptySet()).size();
			BigDecimal totVal = totalValueByUgb.getOrDefault(e.getKey(), BigDecimal.ZERO);
			int bioCount = biodiversityIdsByUgb.getOrDefault(e.getKey(), Collections.emptySet()).size();
			row.setActionCount(bioCount);
			row.setTotalActions(total);
			row.setTotalValue(totVal);
			row.setActionPercentage(total > 0 ? (bioCount * 100.0) / total : 0);
			row.setValuePercentage(totVal.compareTo(BigDecimal.ZERO) > 0
					? row.getValue().multiply(BigDecimal.valueOf(100)).divide(totVal, 1, RoundingMode.HALF_UP).doubleValue()
					: 0);
		}
		biodiversityByUgb = new ArrayList<>(byUgb.values());
		biodiversityByUgb.sort((x, y) -> y.getValue().compareTo(x.getValue()));
		for (Map.Entry<String, BigDecimal> e : totalValueByUgb.entrySet())
		{
			totalApprovedByUgb.put(e.getKey(), e.getValue());
			totalApprovedValue = totalApprovedValue.add(e.getValue());
		}
		for (Map.Entry<String, BiodiversityByUgbRow> e : byUgb.entrySet())
			biodiversityValueByUgb.put(e.getKey(), e.getValue().getValue());
		normalTotalValue = totalApprovedValue.subtract(biodiversityTotalValue);
		if (normalTotalValue.compareTo(BigDecimal.ZERO) < 0)
			normalTotalValue = BigDecimal.ZERO;
		if (totalApprovedValue.compareTo(BigDecimal.ZERO) > 0)
			normalValuePercentage = normalTotalValue.multiply(BigDecimal.valueOf(100)).divide(totalApprovedValue, 1, RoundingMode.HALF_UP).doubleValue();
		this.biodiversityActionIds = biodiversityActionIdsLocal;
		bioPublicBiodiversityCount = pubBioIds.size();
		bioPrivateBiodiversityCount = privBioIds.size();
		bioPublicNormalCount = pubAllIds.size() - pubBioIds.size();
		if (bioPublicNormalCount < 0)
			bioPublicNormalCount = 0;
		bioPrivateNormalCount = privAllIds.size() - privBioIds.size();
		if (bioPrivateNormalCount < 0)
			bioPrivateNormalCount = 0;
		BiodiversityByTypeRow pub = new BiodiversityByTypeRow();
		pub.setTypeLabel("Pública");
		pub.setActionCount(bioPublicBiodiversityCount);
		pub.setNormalActionCount(bioPublicNormalCount);
		pub.setValue(bioPublicBiodiversityValue);
		pub.setNormalValue(bioPublicNormalValue);
		pub.setValuePercentage(getBiodiversityPublicValuePercentage());
		biodiversityByInstitutionType.add(pub);
		BiodiversityByTypeRow priv = new BiodiversityByTypeRow();
		priv.setTypeLabel("Privada");
		priv.setActionCount(bioPrivateBiodiversityCount);
		priv.setNormalActionCount(bioPrivateNormalCount);
		priv.setValue(bioPrivateBiodiversityValue);
		priv.setNormalValue(bioPrivateNormalValue);
		priv.setValuePercentage(getBiodiversityPrivateValuePercentage());
		biodiversityByInstitutionType.add(priv);
	}

	private static String normalizeCode(String c)
	{
		return c == null ? "" : c.trim().toUpperCase();
	}

	private static boolean sameInstitutionCode(String a, String b)
	{
		String na = normalizeCode(a), nb = normalizeCode(b);
		return !na.isEmpty() && na.equals(nb);
	}

	public boolean isAdmin()
	{
		if (loggedInstitution == null || loggedInstitution.getCode() == null)
			return false;
		return ADMIN_UGB_CODE.equals(normalizeCode(loggedInstitution.getCode()));
	}

	public boolean getAdmin()
	{
		return isAdmin();
	}

	public String getLoggedDebug()
	{
		return "login=" + userName + " | UGB=" + getLoggedInstitutionCode() + " | id=" + getLoggedInstitutionId() + " | isAdmin=" + isAdmin();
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
			return;
		try
		{
			UserAccountEntity acc = userAccountService.findByEmail(userName.trim()).orElse(null);
			if (acc == null)
				acc = userAccountService.findByUsername(userName.trim()).orElse(null);
			if (acc == null || acc.getInstitution_id() == null)
				return;
			loggedInstitution = institutionService.findById(acc.getInstitution_id()).orElse(null);
		} catch (Exception ignored)
		{
		}
	}

	private boolean isActionVisible(ActionEntity a)
	{
		if (a == null)
			return false;
		if (isAdmin() || loggedInstitution == null)
			return true;
		if (a.getUgb() == null)
			return false;
		if (a.getUgb().getId() != null && a.getUgb().getId().equals(getLoggedInstitutionId()))
			return true;
		return sameInstitutionCode(a.getUgb().getCode(), getLoggedInstitutionCode());
	}

	private List<ActionEntity> filterActionsByInstitution(List<ActionEntity> all)
	{
		visibleActionIds = new HashSet<>();
		List<ActionEntity> v = new ArrayList<>();
		for (ActionEntity a : all)
		{
			if (isActionVisible(a))
			{
				v.add(a);
				if (a.getId() != null)
					visibleActionIds.add(a.getId());
			}
		}
		return v;
	}

	private void loadUser()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken))
		{
			userName = auth.getName();
			Collection<String> codes = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(x -> x.startsWith("ROLE_"))
					.map(x -> x.substring(5)).collect(Collectors.toList());
			List<RoleEntity> roles = roleRepository.findByCodeIn(codes).stream().filter(r -> Boolean.TRUE.equals(r.getActive())).collect(Collectors.toList());
			if (!roles.isEmpty())
			{
				perfilLabel = roles.stream().map(RoleEntity::getName).collect(Collectors.joining(", "));
				perfilFuncao = roles.stream().map(RoleEntity::getDescription).collect(Collectors.joining(" · "));
			}
		}
		userInitials = userName.isBlank() ? "?" : userName.substring(0, Math.min(2, userName.length())).toUpperCase();
	}

	public void loadIndicatorRelations()
	{
		impactIndicatorRelations = new ArrayList<>();
		resultIndicatorRelations = new ArrayList<>();
		productIndicatorRelations = new ArrayList<>();
		List<ProgramEntity> programs = visiblePrograms();
		Set<Long> vp = new HashSet<>();
		for (ProgramEntity pr : programs)
			if (pr != null && pr.getId() != null)
				vp.add(pr.getId());
		List<SubprogramEntity> subs = visibleSubprograms(programs);
		Set<Long> vs = new HashSet<>();
		for (SubprogramEntity s : subs)
			if (s != null && s.getId() != null)
				vs.add(s.getId());
		try
		{
			List<PillarImpactIndicatorEntity> links = pillarImpactIndicatorService.findAll();
			Map<Long, List<PillarEntity>> byInd = new LinkedHashMap<>();
			Map<Long, ImpactIndicatorEntity> indById = new LinkedHashMap<>();
			if (links != null)
				for (PillarImpactIndicatorEntity l : links)
				{
					if (l == null || l.getPillar() == null || l.getPillar().getId() == null || l.getImpactIndicator() == null
							|| l.getImpactIndicator().getId() == null)
						continue;
					if (l.getYear() != null && l.getYear() != year)
						continue;
					indById.putIfAbsent(l.getImpactIndicator().getId(), l.getImpactIndicator());
					byInd.computeIfAbsent(l.getImpactIndicator().getId(), k -> new ArrayList<>()).add(l.getPillar());
				}
			for (Map.Entry<Long, List<PillarEntity>> e : byInd.entrySet())
			{
				ImpactIndicatorEntity ind = indById.get(e.getKey());
				if (ind == null)
					continue;
				Set<Long> pids = new HashSet<>();
				List<String> codes = new ArrayList<>();
				for (PillarEntity pp : e.getValue())
				{
					pids.add(pp.getId());
					codes.add(pp.getCode() != null ? pp.getCode() : pp.getDescription());
				}
				List<String> acts = new ArrayList<>();
				for (ActionEntity a : actions)
				{
					if (a == null || a.getSubprogram() == null || a.getSubprogram().getProgram() == null || a.getSubprogram().getProgram().getPillar() == null
							|| a.getSubprogram().getProgram().getPillar().getId() == null)
						continue;
					if (!pids.contains(a.getSubprogram().getProgram().getPillar().getId()))
						continue;
					acts.add(a.getCode() != null ? a.getCode() : "Acção " + a.getId());
				}
				IndicatorRelationRow r = new IndicatorRelationRow();
				r.setIndicatorCode(ind.getCode());
				r.setIndicatorName(ind.getName());
				r.setProgramCount(codes.size());
				r.setActionCount(acts.size());
				List<String> all = new ArrayList<>();
				if (!codes.isEmpty())
					all.add("Pilares: " + String.join(", ", codes));
				if (!acts.isEmpty())
					all.add("Acções: " + String.join(", ", acts));
				r.setLinkedNames(String.join(" | ", all));
				impactIndicatorRelations.add(r);
			}
			impactIndicatorRelations.sort(Comparator.comparing(r -> r.getIndicatorCode() != null ? r.getIndicatorCode() : "", String.CASE_INSENSITIVE_ORDER));
		} catch (Exception ignored)
		{
		}
		try
		{
			List<ProgramResultIndicatorEntity> links = programResultIndicatorService.findAll();
			Map<Long, List<ProgramEntity>> byInd = new LinkedHashMap<>();
			Map<Long, ResultIndicatorEntity> indById = new LinkedHashMap<>();
			if (links != null)
				for (ProgramResultIndicatorEntity l : links)
				{
					if (l == null || l.getProgram() == null || l.getProgram().getId() == null || l.getResultIndicator() == null
							|| l.getResultIndicator().getId() == null)
						continue;
					if (!vp.contains(l.getProgram().getId()))
						continue;
					indById.putIfAbsent(l.getResultIndicator().getId(), l.getResultIndicator());
					byInd.computeIfAbsent(l.getResultIndicator().getId(), k -> new ArrayList<>()).add(l.getProgram());
				}
			for (Map.Entry<Long, List<ProgramEntity>> e : byInd.entrySet())
			{
				ResultIndicatorEntity ind = indById.get(e.getKey());
				if (ind == null)
					continue;
				Set<Long> pids = new HashSet<>();
				List<String> codes = new ArrayList<>();
				for (ProgramEntity pr : e.getValue())
				{
					pids.add(pr.getId());
					codes.add(pr.getCode() != null ? pr.getCode() : "Programa " + pr.getId());
				}
				List<String> acts = new ArrayList<>();
				for (ActionEntity a : actions)
				{
					if (a == null || a.getSubprogram() == null || a.getSubprogram().getProgram() == null || a.getSubprogram().getProgram().getId() == null)
						continue;
					if (!pids.contains(a.getSubprogram().getProgram().getId()))
						continue;
					acts.add(a.getCode() != null ? a.getCode() : "Acção " + a.getId());
				}
				IndicatorRelationRow r = new IndicatorRelationRow();
				r.setIndicatorCode(ind.getCode());
				r.setIndicatorName(ind.getName());
				r.setProgramCount(codes.size());
				r.setActionCount(acts.size());
				List<String> all = new ArrayList<>();
				if (!codes.isEmpty())
					all.add("Programas: " + String.join(", ", codes));
				if (!acts.isEmpty())
					all.add("Acções: " + String.join(", ", acts));
				r.setLinkedNames(String.join(" | ", all));
				resultIndicatorRelations.add(r);
			}
			resultIndicatorRelations.sort(Comparator.comparing(r -> r.getIndicatorCode() != null ? r.getIndicatorCode() : "", String.CASE_INSENSITIVE_ORDER));
		} catch (Exception ignored)
		{
		}
		try
		{
			List<SubprogramProductIndicatorEntity> links = subprogramProductIndicatorService.findAll();
			Map<Long, List<SubprogramEntity>> byInd = new LinkedHashMap<>();
			Map<Long, ProductIndicatorEntity> indById = new LinkedHashMap<>();
			if (links != null)
				for (SubprogramProductIndicatorEntity l : links)
				{
					if (l == null || l.getSubprogram() == null || l.getSubprogram().getId() == null || l.getProductIndicator() == null
							|| l.getProductIndicator().getId() == null)
						continue;
					if (!vs.contains(l.getSubprogram().getId()))
						continue;
					indById.putIfAbsent(l.getProductIndicator().getId(), l.getProductIndicator());
					byInd.computeIfAbsent(l.getProductIndicator().getId(), k -> new ArrayList<>()).add(l.getSubprogram());
				}
			for (Map.Entry<Long, List<SubprogramEntity>> e : byInd.entrySet())
			{
				ProductIndicatorEntity ind = indById.get(e.getKey());
				if (ind == null)
					continue;
				Set<Long> sids = new HashSet<>();
				List<String> codes = new ArrayList<>();
				for (SubprogramEntity s : e.getValue())
				{
					sids.add(s.getId());
					codes.add(s.getCode() != null ? s.getCode() : "Subprograma " + s.getId());
				}
				List<String> acts = new ArrayList<>();
				for (ActionEntity a : actions)
				{
					if (a == null || a.getSubprogram() == null || a.getSubprogram().getId() == null)
						continue;
					if (!sids.contains(a.getSubprogram().getId()))
						continue;
					acts.add(a.getCode() != null ? a.getCode() : "Acção " + a.getId());
				}
				IndicatorRelationRow r = new IndicatorRelationRow();
				r.setIndicatorCode(ind.getCode());
				r.setIndicatorName(ind.getName());
				r.setSubprogramCount(codes.size());
				r.setActionCount(acts.size());
				List<String> all = new ArrayList<>();
				if (!codes.isEmpty())
					all.add("Subprogramas: " + String.join(", ", codes));
				if (!acts.isEmpty())
					all.add("Acções: " + String.join(", ", acts));
				r.setLinkedNames(String.join(" | ", all));
				productIndicatorRelations.add(r);
			}
			productIndicatorRelations.sort(Comparator.comparing(r -> r.getIndicatorCode() != null ? r.getIndicatorCode() : "", String.CASE_INSENSITIVE_ORDER));
		} catch (Exception ignored)
		{
		}
	}

	private List<ProgramEntity> visiblePrograms()
	{
		try
		{
			List<ProgramEntity> all = Objects.requireNonNullElse(programService.findAll(), List.of());
			if (isAdmin() || loggedInstitution == null)
				return all;
			List<ProgramEntity> out = new ArrayList<>();
			for (ProgramEntity pr : all)
			{
				if (pr == null || pr.getInstitution() == null)
					continue;
				if (pr.getInstitution().getId() != null && pr.getInstitution().getId().equals(getLoggedInstitutionId()))
					out.add(pr);
				else if (sameInstitutionCode(pr.getInstitution().getCode(), getLoggedInstitutionCode()))
					out.add(pr);
			}
			return out;
		} catch (Exception ignored)
		{
			return new ArrayList<>();
		}
	}

	private List<SubprogramEntity> visibleSubprograms(List<ProgramEntity> programs)
	{
		try
		{
			List<SubprogramEntity> all = Objects.requireNonNullElse(subprogramService.findAll(year), List.of());
			if (isAdmin() || loggedInstitution == null)
				return all;
			Set<Long> ids = new HashSet<>();
			for (ProgramEntity pr : programs)
				if (pr != null && pr.getId() != null)
					ids.add(pr.getId());
			List<SubprogramEntity> out = new ArrayList<>();
			for (SubprogramEntity s : all)
			{
				if (s == null || s.getProgram() == null || s.getProgram().getId() == null)
					continue;
				if (ids.contains(s.getProgram().getId()))
					out.add(s);
			}
			return out;
		} catch (Exception ignored)
		{
			return new ArrayList<>();
		}
	}

	public List<IndicatorRelationRow> getImpactIndicatorRelations()
	{
		return impactIndicatorRelations;
	}

	public List<IndicatorRelationRow> getResultIndicatorRelations()
	{
		return resultIndicatorRelations;
	}

	public List<IndicatorRelationRow> getProductIndicatorRelations()
	{
		return productIndicatorRelations;
	}

	public int getTotalImpactIndicatorLinks()
	{
		int t = 0;
		for (IndicatorRelationRow r : impactIndicatorRelations)
			t += r.getProgramCount() + r.getActionCount();
		return t;
	}

	public int getTotalResultIndicatorLinks()
	{
		int t = 0;
		for (IndicatorRelationRow r : resultIndicatorRelations)
			t += r.getProgramCount() + r.getActionCount();
		return t;
	}

	public int getTotalProductIndicatorLinks()
	{
		int t = 0;
		for (IndicatorRelationRow r : productIndicatorRelations)
			t += r.getSubprogramCount() + r.getActionCount();
		return t;
	}

	public static class IndicatorRelationRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String indicatorCode, indicatorName, linkedNames;
		private int programCount, subprogramCount, actionCount;

		public String getIndicatorCode()
		{
			return indicatorCode;
		}

		public void setIndicatorCode(String v)
		{
			indicatorCode = v;
		}

		public String getIndicatorName()
		{
			return indicatorName;
		}

		public void setIndicatorName(String v)
		{
			indicatorName = v;
		}

		public int getProgramCount()
		{
			return programCount;
		}

		public void setProgramCount(int v)
		{
			programCount = v;
		}

		public int getSubprogramCount()
		{
			return subprogramCount;
		}

		public void setSubprogramCount(int v)
		{
			subprogramCount = v;
		}

		public int getActionCount()
		{
			return actionCount;
		}

		public void setActionCount(int v)
		{
			actionCount = v;
		}

		public String getLinkedNames()
		{
			return linkedNames;
		}

		public void setLinkedNames(String v)
		{
			linkedNames = v;
		}
	}

	private void loadCounters()
	{
		totalActions = actions.size();
		try
		{
			totalProjects = visiblePrograms().size();
		} catch (Exception ignored)
		{
			totalProjects = 0;
		}
		List<ActionTargetEntity> all = Objects.requireNonNullElse(actionTargetService.findAll(), List.of());
		List<ActionTargetEntity> vis = new ArrayList<>();
		visibleTargetIds = new HashSet<>();
		for (ActionTargetEntity at : all)
		{
			if (at == null)
				continue;
			if (!isAdmin() && loggedInstitution != null)
			{
				ActionEntity la = at.getAction();
				if (la == null || la.getId() == null || !visibleActionIds.contains(la.getId()))
					continue;
			}
			vis.add(at);
			if (at.getTarget() != null && at.getTarget().getId() != null)
				visibleTargetIds.add(at.getTarget().getId());
		}
		totalActionTargets = vis.size();
		totalTargets = (isAdmin() || loggedInstitution == null) ? size(targetService.findAll()) : visibleTargetIds.size();
		totalInstruments = size(instrumentService.findAll());
		totalIndicators = totalTargets + totalInstruments;
		indicatorBreakdown = new ArrayList<>();
		indicatorBreakdown.add(new IndicatorBreakdown(1, "Metas", totalTargets,
				isAdmin() ? "Metas registadas no sistema." : "Metas ligadas às acções da tua instituição.", "pi pi-flag", "#15803d"));
		indicatorBreakdown.add(new IndicatorBreakdown(2, "Instrumentos Estratégicos", totalInstruments, "Documentos / instrumentos que orientam as acções.",
				"pi pi-file", "#1d4ed8"));
		indicatorBreakdown.add(new IndicatorBreakdown(3, "Metas por Acção", totalActionTargets, "Metas ligadas a uma acção.", "pi pi-link", "#b45309"));
	}

	private void loadInstitutionCounts()
	{
		if (isAdmin() || loggedInstitution == null)
		{
			List<InstitutionEntity> ins = institutionService.findAll();
			List<SectorEntity> secs = sectorService.findAll();
			totalInstitutions = ins == null ? 0 : ins.size();
			activeInstitutions = 0;
			if (ins != null)
				for (InstitutionEntity i : ins)
					if (i != null && i.getStatus() != null && ("ACTIVE".equalsIgnoreCase(i.getStatus()) || "ACTIVO".equalsIgnoreCase(i.getStatus())))
						activeInstitutions++;
			totalSectors = secs == null ? 0 : secs.size();
			activeSectors = 0;
			if (secs != null)
				for (SectorEntity s : secs)
					if (s != null && Boolean.TRUE.equals(s.getActive()))
						activeSectors++;
		} else
		{
			totalInstitutions = 1;
			activeInstitutions = loggedInstitution.getStatus() != null
					&& ("ACTIVE".equalsIgnoreCase(loggedInstitution.getStatus()) || "ACTIVO".equalsIgnoreCase(loggedInstitution.getStatus())) ? 1 : 0;
			totalSectors = 0;
			activeSectors = 0;
		}
	}

	public String getTargetsByInstrumentLabelsJson()
	{
		Map<String, Long> d = getTargetsByInstrument();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (String n : d.keySet())
		{
			if (!f)
				sb.append(",");
			f = false;
			sb.append("\"").append(escapeJson(n)).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getTargetsByInstrumentDataJson()
	{
		Map<String, Long> d = getTargetsByInstrument();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (Long c : d.values())
		{
			if (!f)
				sb.append(",");
			f = false;
			sb.append(c == null ? 0 : c);
		}
		sb.append("]");
		return sb.toString();
	}

	private Map<String, Long> getTargetsByInstrument()
	{
		Map<String, Long> by = new LinkedHashMap<>();
		Map<Long, String> names = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> ins = strategicInstrumentService.findAll();
			if (ins != null)
				for (StrategicInstrumentEntity i : ins)
				{
					if (i == null || i.getId() == null)
						continue;
					String n = i.getName();
					if (n == null || n.trim().isEmpty())
						n = i.getDescription();
					if (n == null || n.trim().isEmpty())
						n = "Instrumento " + i.getId();
					names.put(i.getId(), n.trim());
				}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<TargetEntity> ts = targetService.findAll();
			if (ts != null)
				for (TargetEntity t : ts)
				{
					if (t == null)
						continue;
					if (!isAdmin() && loggedInstitution != null && t.getId() != null && !visibleTargetIds.contains(t.getId()))
						continue;
					Long id = t.getStrategic_instrument_id() != null ? t.getStrategic_instrument_id().getId() : null;
					String n = id != null ? names.get(id) : null;
					if (n == null || n.trim().isEmpty())
						n = "Sem Instrumento";
					by.put(n, by.getOrDefault(n, 0L) + 1L);
				}
		} catch (Exception ignored)
		{
		}
		return by;
	}

	private Map<Long, Set<String>> getInstrumentsByActionId()
	{
		Map<Long, Set<String>> by = new HashMap<>();
		Map<Long, String> names = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> ins = strategicInstrumentService.findAll();
			if (ins != null)
				for (StrategicInstrumentEntity i : ins)
				{
					if (i == null || i.getId() == null)
						continue;
					String n = i.getName();
					if (n == null || n.trim().isEmpty())
						n = i.getDescription();
					if (n == null || n.trim().isEmpty())
						n = "Instrumento " + i.getId();
					names.put(i.getId(), n.trim());
				}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<ActionTargetEntity> ats = actionTargetService.findAll();
			if (ats != null)
				for (ActionTargetEntity at : ats)
				{
					if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
						continue;
					if (!visibleActionIds.contains(at.getAction().getId()))
						continue;
					Long id = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
					String n = id != null ? names.get(id) : null;
					if (n == null || n.trim().isEmpty())
						n = "Sem Instrumento";
					by.computeIfAbsent(at.getAction().getId(), k -> new HashSet<>()).add(n);
				}
		} catch (Exception ignored)
		{
		}
		return by;
	}

	public String getInstitutionInstrumentChartModel()
	{
		Map<Long, Set<String>> byAct = new HashMap<>();
		Map<Long, String> names = new HashMap<>();
		try
		{
			List<StrategicInstrumentEntity> ins = strategicInstrumentService.findAll();
			if (ins != null)
				for (StrategicInstrumentEntity i : ins)
				{
					if (i == null || i.getId() == null)
						continue;
					String c = i.getAcronym();
					if (c == null || c.trim().isEmpty())
						c = "INST-" + i.getId();
					names.put(i.getId(), c.trim().toUpperCase());
				}
		} catch (Exception ignored)
		{
		}
		try
		{
			List<ActionTargetEntity> ats = actionTargetService.findAll();
			if (ats != null)
				for (ActionTargetEntity at : ats)
				{
					if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
						continue;
					if (!visibleActionIds.contains(at.getAction().getId()))
						continue;
					Long id = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
					String n = id != null ? names.get(id) : null;
					if (n == null || n.trim().isEmpty())
						n = "SEM";
					byAct.computeIfAbsent(at.getAction().getId(), k -> new HashSet<>()).add(n);
				}
		} catch (Exception ignored)
		{
		}
		Map<String, long[]> g = new LinkedHashMap<>();
		for (ActionEntity a : actions)
		{
			if (a == null)
				continue;
			String uc = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			Set<String> ns = byAct.get(a.getId());
			if (ns == null || ns.isEmpty())
				ns = Set.of("SEM");
			for (String n : ns)
			{
				String label = uc + " — " + n;
				long[] c = g.computeIfAbsent(label, k -> new long[5]);
				if (a.getEstado() == ActionEstadoEnum.CRIADA)
					c[0]++;
				if (a.getEstado() == ActionEstadoEnum.EM_CURSO)
					c[1]++;
				if (a.getEstado() == ActionEstadoEnum.PLANIFICADA)
					c[2]++;
				if (a.getEstado() == ActionEstadoEnum.ORÇAMENTADA)
					c[3]++;
				if (a.getEstado() == ActionEstadoEnum.EXECUTADA || a.getEstado() == ActionEstadoEnum.CONCLUIDO)
					c[4]++;
			}
		}
		List<String> labels = new ArrayList<>(g.keySet());
		Collections.sort(labels);
		List<Long> c0 = new ArrayList<>(), c1 = new ArrayList<>(), c2 = new ArrayList<>(), c3 = new ArrayList<>(), c4 = new ArrayList<>();
		for (String l : labels)
		{
			long[] c = g.get(l);
			c0.add(c[0]);
			c1.add(c[1]);
			c2.add(c[2]);
			c3.add(c[3]);
			c4.add(c[4]);
		}
		StringBuilder lj = new StringBuilder("[");
		for (int i = 0; i < labels.size(); i++)
		{
			if (i > 0)
				lj.append(",");
			lj.append("\"").append(escapeJson(labels.get(i))).append("\"");
		}
		lj.append("]");
		return "{\"type\":\"bar\",\"data\":{\"labels\":%s,\"datasets\":[{\"label\":\"Criadas\",\"data\":%s,\"backgroundColor\":\"#64748b\",\"borderRadius\":6},{\"label\":\"Em curso\",\"data\":%s,\"backgroundColor\":\"#1d4ed8\",\"borderRadius\":6},{\"label\":\"Planificadas\",\"data\":%s,\"backgroundColor\":\"#e8b13a\",\"borderRadius\":6},{\"label\":\"Orçamentadas\",\"data\":%s,\"backgroundColor\":\"#7c3aed\",\"borderRadius\":6},{\"label\":\"Executadas\",\"data\":%s,\"backgroundColor\":\"#15803d\",\"borderRadius\":6}]},\"options\":{\"maintainAspectRatio\":false,\"plugins\":{\"legend\":{\"position\":\"bottom\"}},\"scales\":{\"y\":{\"beginAtZero\":true,\"ticks\":{\"precision\":0}},\"x\":{\"ticks\":{\"maxRotation\":45,\"minRotation\":45}}}}}"
				.formatted(lj.toString(), c0.toString(), c1.toString(), c2.toString(), c3.toString(), c4.toString());
	}

	public String getInstitutionValuesLabelsJson()
	{
		List<ActionEntity> list = visibleActionsWithValues();
		StringBuilder sb = new StringBuilder("[");
		boolean f = true;
		for (ActionEntity a : list)
		{
			if (!f)
				sb.append(",");
			f = false;
			sb.append("\"").append(escapeJson(actionValuesLabel(a))).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getInstitutionValuesDatasetsJson()
	{
		List<ActionEntity> list = visibleActionsWithValues();
		StringBuilder pp = new StringBuilder("[");
		StringBuilder e = new StringBuilder("[");
		for (int j = 0; j < list.size(); j++)
		{
			if (j > 0)
			{
				pp.append(",");
				e.append(",");
			}
			pp.append(plannedByAction(list.get(j).getId()).toPlainString());
			e.append(executedByAction(list.get(j).getId()).toPlainString());
		}
		pp.append("]");
		e.append("]");
		return "[" + "{\"label\":\"Planificado\",\"data\":" + pp
				+ ",\"borderColor\":\"#e8b13a\",\"backgroundColor\":\"#e8b13a\",\"borderWidth\":3,\"pointRadius\":5,\"tension\":0.35},{\"label\":\"Executado\",\"data\":"
				+ e + ",\"borderColor\":\"#15803d\",\"backgroundColor\":\"#15803d\",\"borderWidth\":3,\"pointRadius\":5,\"tension\":0.35}]";
	}

	private List<ActionEntity> visibleActionsWithValues()
	{
		List<ActionEntity> list = new ArrayList<>();
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
				continue;
			if (plannedByAction(a.getId()).compareTo(BigDecimal.ZERO) == 0 && executedByAction(a.getId()).compareTo(BigDecimal.ZERO) == 0)
				continue;
			list.add(a);
		}
		list.sort(Comparator.comparing(a -> a.getCode() != null ? a.getCode() : "", String.CASE_INSENSITIVE_ORDER));
		return list;
	}

	private String actionValuesLabel(ActionEntity a)
	{
		String code = a.getCode() != null ? a.getCode() : "SEM-CÓDIGO";
		if (!isAdmin())
			return code;
		String ugb = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
		return ugb + " — " + code;
	}

	public List<UgbActions> getActionsByUgb()
	{
		Map<String, UgbActions> by = new TreeMap<>();
		Map<Long, Set<String>> ins = getInstrumentsByActionId();
		for (ActionEntity a : actions)
		{
			if (a == null)
				continue;
			String code = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
			String name = a.getUgb() != null && a.getUgb().getName() != null ? a.getUgb().getName() : "";
			UgbActions g = by.computeIfAbsent(code, k -> new UgbActions(code, name));
			Set<String> ns = ins.get(a.getId());
			g.getRows()
					.add(new UgbActionRow(a.getCode(), Objects.toString(a.getDescription(), ""),
							ns == null || ns.isEmpty() ? "Sem Instrumento" : String.join(", ", new TreeSet<>(ns)),
							a.getEstado() != null ? a.getEstado().getLabel() : "-", a.getStartDate() != null ? a.getStartDate().toString() : "-",
							plannedByAction(a.getId()), executedByAction(a.getId()), abrangenciaLabel(normalizeAbrangencia(a.getAbrangencia()))));
		}
		for (UgbActions g : by.values())
		{
			BigDecimal pp = BigDecimal.ZERO, e = BigDecimal.ZERO;
			for (UgbActionRow r : g.getRows())
			{
				pp = pp.add(r.getPlanned());
				e = e.add(r.getExecuted());
			}
			g.setPlannedTotal(pp);
			g.setExecutedTotal(e);
		}
		return new ArrayList<>(by.values());
	}

	private ActionEntity findVisibleAction(Long id)
	{
		if (id == null || actions == null)
			return null;
		for (ActionEntity a : actions)
		{
			if (a != null && id.equals(a.getId()))
				return a;
		}
		return null;
	}

	private boolean isPlannedAction(Long actionId)
	{
		ActionEntity a = findVisibleAction(actionId);
		return a != null && a.getEstado() == ActionEstadoEnum.PLANIFICADA;
	}

	private boolean isExecutedAction(Long actionId)
	{
		ActionEntity a = findVisibleAction(actionId);
		return a != null && a.getEstado() == ActionEstadoEnum.EXECUTADA;
	}

	private BigDecimal plannedByAction(Long id)
	{
		if (id == null)
			return BigDecimal.ZERO;
		if (!isPlannedAction(id))
			return BigDecimal.ZERO;
		BigDecimal t = BigDecimal.ZERO;
		try
		{
			List<ActionPlannedEntity> l = actionPlannedService.findAll();
			if (l != null)
				for (ActionPlannedEntity pr : l)
				{
					if (pr == null || pr.getPlannedValue() == null || !Boolean.TRUE.equals(pr.getActive()))
						continue;
					if (pr.getYear() == null || pr.getYear() != year)
						continue;
					if (pr.getAction() == null || !id.equals(pr.getAction().getId()))
						continue;
					t = t.add(pr.getPlannedValue());
				}
		} catch (Exception ignored)
		{
		}
		return t;
	}

	private BigDecimal executedByAction(Long id)
	{
		if (id == null)
			return BigDecimal.ZERO;
		if (!isExecutedAction(id))
			return BigDecimal.ZERO;
		BigDecimal t = BigDecimal.ZERO;
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(id);
			if (budgets != null)
				for (ActionBudgetEntity b : budgets)
				{
					if (b == null || b.getApproved_amount() == null)
						continue;
					t = t.add(b.getApproved_amount());
				}
		} catch (Exception ignored)
		{
		}
		return t;
	}

	private boolean isExecutionOfYear(ActionExecutionEntity e, int targetYear)
	{
		if (e == null)
			return false;
		try
		{
			if (e.getFiscal_year() != null && e.getFiscal_year().getYear() != null)
				return e.getFiscal_year().getYear() == targetYear;
		} catch (Exception ignored)
		{
		}
		LocalDate d = null;
		try
		{
			d = e.getPeriod_start() != null ? e.getPeriod_start() : e.getPeriod_end();
		} catch (Exception ignored)
		{
		}
		if (d != null)
			return d.getYear() == targetYear;
		return false;
	}

	public static class UgbActions implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final String ugbCode, ugbName;
		private final List<UgbActionRow> rows = new ArrayList<>();
		private BigDecimal plannedTotal = BigDecimal.ZERO, executedTotal = BigDecimal.ZERO;

		public UgbActions(String c, String n)
		{
			ugbCode = c;
			ugbName = n;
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

		public void setPlannedTotal(BigDecimal v)
		{
			plannedTotal = v;
		}

		public BigDecimal getExecutedTotal()
		{
			return executedTotal;
		}

		public void setExecutedTotal(BigDecimal v)
		{
			executedTotal = v;
		}
	}

	public static class UgbActionRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final String code, description, instruments, estado, startDate, abrangenciaLabel;
		private final BigDecimal planned, executed;

		public UgbActionRow(String c, String d, String i, String e, String s, BigDecimal pp, BigDecimal x, String abrangenciaLabel)
		{
			code = c;
			description = d;
			instruments = i;
			estado = e;
			startDate = s;
			planned = pp;
			executed = x;
			this.abrangenciaLabel = abrangenciaLabel;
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

		public String getAbrangenciaLabel()
		{
			return abrangenciaLabel;
		}
	}

	public String getExportUgb()
	{
		return exportUgb;
	}

	public void setExportUgb(String v)
	{
		exportUgb = v;
	}

	public boolean isExportPlanned()
	{
		return exportPlanned;
	}

	public void setExportPlanned(boolean v)
	{
		exportPlanned = v;
	}

	public boolean isExportTargets()
	{
		return exportTargets;
	}

	public void setExportTargets(boolean v)
	{
		exportTargets = v;
	}

	public boolean isExportBudgets()
	{
		return exportBudgets;
	}

	public void setExportBudgets(boolean v)
	{
		exportBudgets = v;
	}

	public boolean isExportSummary()
	{
		return exportSummary;
	}

	public void setExportSummary(boolean v)
	{
		exportSummary = v;
	}

	public List<String> getExportUgbOptions()
	{
		List<String> o = new ArrayList<>();
		o.add("ALL");
		for (UgbActions g : getActionsByUgb())
			if (g != null && g.getUgbCode() != null && !o.contains(g.getUgbCode()))
				o.add(g.getUgbCode());
		return o;
	}

	private boolean exportIncludesUgb(String c)
	{
		return exportUgb == null || "ALL".equals(exportUgb) || exportUgb.equals(c);
	}

	public String getExecutionRateLabelsJson()
	{
		List<UgbActions> l = executionRateGroups();
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < l.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append("\"").append(escapeJson(l.get(i).getUgbCode())).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getExecutionRateDatasetsJson()
	{
		List<UgbActions> l = executionRateGroups();
		StringBuilder d = new StringBuilder("[");
		StringBuilder col = new StringBuilder("[");
		for (int i = 0; i < l.size(); i++)
		{
			if (i > 0)
			{
				d.append(",");
				col.append(",");
			}
			d.append(executionRate(l.get(i)).toPlainString());
			col.append("\"").append(executionRateColor(l.get(i))).append("\"");
		}
		d.append("]");
		col.append("]");
		return "[{\"label\":\"Taxa de execução (%)\",\"data\":" + d + ",\"backgroundColor\":" + col + ",\"borderWidth\":0,\"borderRadius\":6}]";
	}

	public String getExecutionRateDetailsJson()
	{
		List<UgbActions> l = executionRateGroups();
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < l.size(); i++)
		{
			UgbActions g = l.get(i);
			if (i > 0)
				sb.append(",");
			sb.append("{\"planned\":").append(g.getPlannedTotal() != null ? g.getPlannedTotal().toPlainString() : "0").append(",\"executed\":")
					.append(g.getExecutedTotal() != null ? g.getExecutedTotal().toPlainString() : "0").append("}");
		}
		sb.append("]");
		return sb.toString();
	}

	private List<UgbActions> executionRateGroups()
	{
		List<UgbActions> l = new ArrayList<>();
		for (UgbActions g : getActionsByUgb())
			if (g != null && g.getPlannedTotal() != null && g.getPlannedTotal().compareTo(BigDecimal.ZERO) > 0)
				l.add(g);
		l.sort((a, c) -> executionRate(c).compareTo(executionRate(a)));
		return l;
	}
	
	public int getPlannedPercentage()
	{
	    BigDecimal planned = getPlannedActionsTotal() != null ? getPlannedActionsTotal() : BigDecimal.ZERO;
	    BigDecimal executed = getExecutedActionsTotal() != null ? getExecutedActionsTotal() : BigDecimal.ZERO;
	    BigDecimal total = planned.add(executed);
	    if (total.signum() == 0) return 0;
	    return (int) Math.round(planned.doubleValue() * 100 / total.doubleValue());
	}

	public int getExecutedPercentage()
	{
	    BigDecimal planned = getPlannedActionsTotal() != null ? getPlannedActionsTotal() : BigDecimal.ZERO;
	    BigDecimal executed = getExecutedActionsTotal() != null ? getExecutedActionsTotal() : BigDecimal.ZERO;
	    BigDecimal total = planned.add(executed);
	    if (total.signum() == 0) return 0;
	    return (int) Math.round(executed.doubleValue() * 100 / total.doubleValue());
	}

	private BigDecimal executionRate(UgbActions g)
	{
		if (g == null || g.getPlannedTotal() == null || g.getPlannedTotal().compareTo(BigDecimal.ZERO) == 0)
			return BigDecimal.ZERO;
		BigDecimal e = g.getExecutedTotal() != null ? g.getExecutedTotal() : BigDecimal.ZERO;
		return e.multiply(new BigDecimal("100")).divide(g.getPlannedTotal(), 1, RoundingMode.HALF_UP);
	}

	private String executionRateColor(UgbActions g)
	{
		BigDecimal r = executionRate(g);
		if (r.compareTo(new BigDecimal("75")) >= 0)
			return "#15803d";
		if (r.compareTo(new BigDecimal("40")) >= 0)
			return "#e8b13a";
		return "#b8452f";
	}

	public void exportActionsXlsx() throws Exception
	{
		List<List<String>> rows = new ArrayList<>();
		rows.add(List.of("UGB", "Código da Acção", "Acção", "Instrumento", "Estado", "Início", "Planificado (MZN)", "Executado (MZN)"));
		for (UgbActions g : getActionsByUgb())
		{
			if (g == null || !exportIncludesUgb(g.getUgbCode()))
				continue;
			for (UgbActionRow r : g.getRows())
				rows.add(List.of(g.getUgbCode(), Objects.toString(r.getCode(), ""), Objects.toString(r.getDescription(), ""),
						Objects.toString(r.getInstruments(), ""), Objects.toString(r.getEstado(), ""), Objects.toString(r.getStartDate(), ""),
						r.getPlanned() != null ? r.getPlanned().toPlainString() : "0", r.getExecuted() != null ? r.getExecuted().toPlainString() : "0"));
			rows.add(List.of("Total UGB " + g.getUgbCode(), "", "", "", "", "", g.getPlannedTotal() != null ? g.getPlannedTotal().toPlainString() : "0",
					g.getExecutedTotal() != null ? g.getExecutedTotal().toPlainString() : "0"));
		}
		byte[] x = buildXlsx(List.of("Acções"), List.of(rows));
		FacesContext ctx = FacesContext.getCurrentInstance();
		ExternalContext ext = ctx.getExternalContext();
		ext.responseReset();
		ext.setResponseContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		String ugb = exportUgb == null || "ALL".equals(exportUgb) ? "todas-UGBs" : exportUgb;
		ext.setResponseHeader("Content-Disposition", "attachment; filename=\"accoes-" + ugb + "-" + year + ".xlsx\"");
		ext.getResponseOutputStream().write(x);
		ctx.responseComplete();
	}

	public void exportXlsx() throws Exception
	{
		boolean any = exportPlanned || exportTargets || exportBudgets || exportSummary;
		boolean planned = any ? exportPlanned : true;
		boolean targets = any ? exportTargets : true;
		boolean budgets = any ? exportBudgets : true;
		boolean summary = any ? exportSummary : true;
		List<String> names = new ArrayList<>();
		List<List<List<String>>> sheets = new ArrayList<>();
		if (summary)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Instituição", "Nº de Acções", "Planificado Total (MZN)", "Executado Total (MZN)"));
			for (UgbActions g : getActionsByUgb())
			{
				if (!exportIncludesUgb(g.getUgbCode()))
					continue;
				rows.add(List.of(g.getUgbCode(), g.getUgbName(), String.valueOf(g.getRows().size()), g.getPlannedTotal().toPlainString(),
						g.getExecutedTotal().toPlainString()));
			}
			names.add("Resumo por UGB");
			sheets.add(rows);
		}
		if (planned)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Código da Acção", "Acção", "Instrumento", "Estado", "Início", "Ano", "Valor Planificado (MZN)"));
			Map<Long, Set<String>> ins = getInstrumentsByActionId();
			Map<Long, ActionEntity> byId = new HashMap<>();
			for (ActionEntity a : actions)
				if (a != null && a.getId() != null)
					byId.put(a.getId(), a);
			try
			{
				List<ActionPlannedEntity> l = actionPlannedService.findAll();
				if (l != null)
					for (ActionPlannedEntity pr : l)
					{
						if (pr == null || pr.getPlannedValue() == null || !Boolean.TRUE.equals(pr.getActive()))
							continue;
						if (pr.getYear() == null || pr.getYear() != year)
							continue;
						if (pr.getAction() == null || pr.getAction().getId() == null)
							continue;
						ActionEntity a = byId.get(pr.getAction().getId());
						if (a == null)
							continue;
						if (a.getEstado() != ActionEstadoEnum.PLANIFICADA)
							continue;
						String uc = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
						if (!exportIncludesUgb(uc))
							continue;
						Set<String> ns = ins.get(a.getId());
						rows.add(List.of(uc, Objects.toString(a.getCode(), ""), Objects.toString(a.getDescription(), ""),
								ns == null || ns.isEmpty() ? "Sem Instrumento" : String.join(", ", new TreeSet<>(ns)),
								a.getEstado() != null ? a.getEstado().getLabel() : "-", a.getStartDate() != null ? a.getStartDate().toString() : "-",
								pr.getYear() != null ? String.valueOf(pr.getYear()) : String.valueOf(year), pr.getPlannedValue().toPlainString()));
					}
			} catch (Exception ignored)
			{
			}
			names.add("Accoes Planificadas");
			sheets.add(rows);
		}
		if (targets)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Código da Acção", "Acção", "Meta", "Instrumento"));
			Map<Long, String> insNames = new HashMap<>();
			try
			{
				List<StrategicInstrumentEntity> ins = strategicInstrumentService.findAll();
				if (ins != null)
					for (StrategicInstrumentEntity i : ins)
					{
						if (i != null && i.getId() != null)
						{
							String n = i.getName();
							if (n == null || n.trim().isEmpty())
								n = i.getDescription();
							insNames.put(i.getId(), n != null ? n.trim() : "Instrumento " + i.getId());
						}
					}
			} catch (Exception ignored)
			{
			}
			Map<Long, ActionEntity> byId = new HashMap<>();
			for (ActionEntity a : actions)
				if (a != null && a.getId() != null)
					byId.put(a.getId(), a);
			try
			{
				List<ActionTargetEntity> l = actionTargetService.findAll();
				if (l != null)
					for (ActionTargetEntity at : l)
					{
						if (at == null || at.getAction() == null || at.getAction().getId() == null || at.getTarget() == null)
							continue;
						ActionEntity a = byId.get(at.getAction().getId());
						if (a == null)
							continue;
						String uc = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
						if (!exportIncludesUgb(uc))
							continue;
						Long id = at.getTarget().getStrategic_instrument_id() != null ? at.getTarget().getStrategic_instrument_id().getId() : null;
						String inst = id != null ? insNames.get(id) : null;
						if (inst == null || inst.trim().isEmpty())
							inst = "Sem Instrumento";
						rows.add(List.of(uc, Objects.toString(a.getCode(), ""), Objects.toString(a.getDescription(), ""),
								Objects.toString(at.getTarget().getDescription(), ""), inst));
					}
			} catch (Exception ignored)
			{
			}
			names.add("Metas por Accao");
			sheets.add(rows);
		}
		if (budgets)
		{
			List<List<String>> rows = new ArrayList<>();
			rows.add(List.of("UGB", "Código da Acção", "Acção", "Estado", "Biodiversidade", "Valor Aprovado / Orçado (MZN)"));
			for (ActionEntity a : actions)
			{
				if (a == null || a.getId() == null)
					continue;
				String uc = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-";
				if (!exportIncludesUgb(uc))
					continue;
				try
				{
					List<ActionBudgetEntity> bl = actionBudgetService.findByActionId(a.getId());
					if (bl == null)
						continue;
					for (ActionBudgetEntity b : bl)
					{
						if (b == null || b.getApproved_amount() == null)
							continue;
						rows.add(List.of(uc, Objects.toString(a.getCode(), ""), Objects.toString(a.getDescription(), ""),
								a.getEstado() != null ? a.getEstado().getLabel() : "-", Boolean.TRUE.equals(b.getBiodiversity()) ? "Sim" : "Não",
								b.getApproved_amount().toPlainString()));
					}
				} catch (Exception ignored)
				{
				}
			}
			names.add("Accoes Orçamentais");
			sheets.add(rows);
		}
		byte[] x = buildXlsx(names, sheets);
		FacesContext ctx = FacesContext.getCurrentInstance();
		ExternalContext ext = ctx.getExternalContext();
		ext.responseReset();
		ext.setResponseContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		String ugb = exportUgb == null || "ALL".equals(exportUgb) ? "todas-UGBs" : exportUgb;
		ext.setResponseHeader("Content-Disposition", "attachment; filename=\"accoes-" + ugb + "-" + year + ".xlsx\"");
		ext.getResponseOutputStream().write(x);
		ctx.responseComplete();
	}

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
				wb.append("<sheet name=\"").append(xmlEscape(sheetNames.get(i))).append("\" sheetId=\"").append(i + 1).append("\" r:id=\"rId").append(i + 1)
						.append("\"/>");
			wb.append("</sheets></workbook>");
			putZip(zip, "xl/workbook.xml", wb.toString());
			StringBuilder rels = new StringBuilder(
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
			for (int i = 0; i < sheetNames.size(); i++)
				rels.append("<Relationship Id=\"rId").append(i + 1)
						.append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
						.append(i + 1).append(".xml\"/>");
			rels.append("</Relationships>");
			putZip(zip, "xl/_rels/workbook.xml.rels", rels.toString());
			for (int i = 0; i < sheets.size(); i++)
				putZip(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", sheetXml(sheets.get(i)));
			putZip(zip, "xl/styles.xml",
					"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><fonts><font><b/></font><font/></fonts><fills><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF15803D\"/><bgColor rgb=\"FF15803D\"/></patternFill></fill></fills><borders><border/></borders><cellStyleXfs><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs><xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" applyFont=\"1\" applyFill=\"1\"/><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellXfs><cellStyles><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>");
		}
		return out.toByteArray();
	}

	private String sheetOverrides(List<String> n)
	{
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < n.size(); i++)
			sb.append("<Override PartName=\"/xl/worksheets/sheet").append(i + 1)
					.append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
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
					sb.append(" s=\"0\"");
				sb.append("><is><t>").append(xmlEscape(row.get(c) != null ? row.get(c) : "")).append("</t></is></c>");
			}
			sb.append("</row>");
		}
		sb.append("</sheetData></worksheet>");
		return sb.toString();
	}

	private String columnName(int idx)
	{
		StringBuilder sb = new StringBuilder();
		int n = idx + 1;
		while (n > 0)
		{
			n--;
			sb.insert(0, (char) ('A' + n % 26));
			n /= 26;
		}
		return sb.toString();
	}

	private void putZip(ZipOutputStream z, String name, String content) throws Exception
	{
		z.putNextEntry(new ZipEntry(name));
		z.write(content.getBytes(StandardCharsets.UTF_8));
		z.closeEntry();
	}

	private String xmlEscape(String v)
	{
		if (v == null)
			return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	private String escapeJson(String v)
	{
		if (v == null)
			return "";
		return v.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
	}

	private static long size(Collection<?> c)
	{
		return c == null ? 0 : c.size();
	}

	private void loadRecentActivities()
	{
		recentActivities = new ArrayList<>();
		if (actions == null)
			return;
		actions.stream().sorted(Comparator.comparingLong((ActionEntity a) -> a.getId() == null ? 0 : a.getId()).reversed()).limit(7).forEach(
				a -> recentActivities.add(new RecentActivity((a.getCode() != null ? a.getCode() + " - " : "") + Objects.toString(a.getDescription(), ""),
						a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-",
						a.getStartDate() != null ? a.getStartDate().toString() : "-", a.getEstado() != null ? a.getEstado().getLabel() : "-")));
	}

	public List<AbrangenciaActionRow> getAbrangenciaActionRows()
	{
		return abrangenciaActionRows;
	}

	public static class AbrangenciaActionRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String abrangenciaLabel, ugbCode, code, description, typeLabel, estado;
		private BigDecimal value = BigDecimal.ZERO;

		public String getAbrangenciaLabel()
		{
			return abrangenciaLabel;
		}

		public void setAbrangenciaLabel(String v)
		{
			abrangenciaLabel = v;
		}

		public String getUgbCode()
		{
			return ugbCode;
		}

		public void setUgbCode(String v)
		{
			ugbCode = v;
		}

		public String getCode()
		{
			return code;
		}

		public void setCode(String v)
		{
			code = v;
		}

		public String getDescription()
		{
			return description;
		}

		public void setDescription(String v)
		{
			description = v;
		}

		public String getTypeLabel()
		{
			return typeLabel;
		}

		public void setTypeLabel(String v)
		{
			typeLabel = v;
		}

		public String getEstado()
		{
			return estado;
		}

		public void setEstado(String v)
		{
			estado = v;
		}

		public BigDecimal getValue()
		{
			return value;
		}

		public void setValue(BigDecimal v)
		{
			value = v;
		}
	}

	private void loadAbrangenciaActionRows()
	{
		abrangenciaActionRows = new ArrayList<>();
		if (actions == null)
			return;
		for (ActionEntity a : actions)
		{
			if (a == null || a.getId() == null)
				continue;
			AbrangenciaActionRow row = new AbrangenciaActionRow();
			row.setAbrangenciaLabel(abrangenciaLabel(normalizeAbrangencia(a.getAbrangencia())));
			row.setUgbCode(a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode() : "-");
			row.setCode(a.getCode());
			row.setDescription(Objects.toString(a.getDescription(), ""));
			boolean isBio = biodiversityActionIds != null && biodiversityActionIds.contains(a.getId());
			row.setTypeLabel(isBio ? "Biodiversidade" : "Normal");
			row.setEstado(a.getEstado() != null ? a.getEstado().getLabel() : "-");
			BigDecimal approved = approvedByAction.getOrDefault(a.getId(), BigDecimal.ZERO);
			BigDecimal bio = biodiversityApprovedByAction.getOrDefault(a.getId(), BigDecimal.ZERO);
			row.setValue(isBio ? bio : approved);
			abrangenciaActionRows.add(row);
		}
		abrangenciaActionRows.sort(Comparator.comparing((AbrangenciaActionRow r) -> r.getAbrangenciaLabel() != null ? r.getAbrangenciaLabel() : "")
				.thenComparing(r -> r.getUgbCode() != null ? r.getUgbCode() : "")
				.thenComparing(r -> r.getCode() != null ? r.getCode() : "", String.CASE_INSENSITIVE_ORDER));
	}

	private void loadYear()
	{
		BigDecimal totalPlanned = BigDecimal.ZERO;
		try
		{
			List<ActionPlannedEntity> pl = actionPlannedService.findAll();
			if (pl != null)
				for (ActionPlannedEntity pr : pl)
				{
					if (pr.getPlannedValue() == null || !Boolean.TRUE.equals(pr.getActive()) || pr.getYear() == null || pr.getYear() != year)
						continue;
					if (pr.getAction() == null || pr.getAction().getId() == null || !visibleActionIds.contains(pr.getAction().getId()))
						continue;
					if (!isPlannedAction(pr.getAction().getId()))
						continue;
					totalPlanned = totalPlanned.add(pr.getPlannedValue());
				}
		} catch (Exception ignored)
		{
		}
		double[] planned = new double[4];
		Arrays.fill(planned, totalPlanned.doubleValue() / 4);
		double[] executed = new double[4];
		BigDecimal totalExecuted = BigDecimal.ZERO;
		try
		{
			if (actions != null)
				for (ActionEntity a : actions)
				{
					if (a == null || a.getId() == null)
						continue;
					if (!isExecutedAction(a.getId()))
						continue;
					BigDecimal v = executedByAction(a.getId());
					if (v == null || v.compareTo(BigDecimal.ZERO) == 0)
						continue;
					totalExecuted = totalExecuted.add(v);
					LocalDate d = a.getStartDate();
					executed[quarter(d)] += v.doubleValue();
				}
		} catch (Exception ignored)
		{
		}
		budgetTotal = totalPlanned;
		executedTotal = totalExecuted;
		executionRate = totalPlanned.signum() > 0 ? (int) Math.round(totalExecuted.doubleValue() * 100 / totalPlanned.doubleValue()) : 0;
		budgetChartModel = "{\"type\":\"bar\",\"data\":{\"labels\":[\"T1\",\"T2\",\"T3\",\"T4\"],\"datasets\":[{\"label\":\"Planificado\",\"data\":%s,\"backgroundColor\":\"#a7d3b4\",\"borderRadius\":6},{\"label\":\"Executado\",\"data\":%s,\"backgroundColor\":\"#15803d\",\"borderRadius\":6}]},\"options\":{\"maintainAspectRatio\":false,\"plugins\":{\"legend\":{\"position\":\"bottom\"}},\"scales\":{\"y\":{\"beginAtZero\":true}}}}"
				.formatted(Arrays.toString(planned), Arrays.toString(executed));
		Map<ActionEstadoEnum, Long> cnt = actions.stream().filter(a -> a.getEstado() != null)
				.collect(Collectors.groupingBy(ActionEntity::getEstado, Collectors.counting()));
		statusChartModel = "{\"type\":\"doughnut\",\"data\":{\"labels\":[\"Criada\",\"Em curso\",\"Planificada\",\"Atrasada\",\"Concluído\",\"Orçamentada\",\"Executado\"],\"datasets\":[{\"data\":[%d,%d,%d,%d,%d,%d,%d],\"backgroundColor\":[\"#9ca3af\",\"#2d6a9f\",\"#e8b13a\",\"#b8452f\",\"#15803d\",\"#6366f1\",\"#0f766e\"],\"borderWidth\":2}]},\"options\":{\"maintainAspectRatio\":false,\"cutout\":\"62%%\",\"plugins\":{\"legend\":{\"position\":\"bottom\"}}}}"
				.formatted(cnt.getOrDefault(ActionEstadoEnum.CRIADA, 0L), cnt.getOrDefault(ActionEstadoEnum.EM_CURSO, 0L),
						cnt.getOrDefault(ActionEstadoEnum.PLANIFICADA, 0L), cnt.getOrDefault(ActionEstadoEnum.ATRASADA, 0L),
						cnt.getOrDefault(ActionEstadoEnum.CONCLUIDO, 0L), cnt.getOrDefault(ActionEstadoEnum.ORÇAMENTADA, 0L),
						cnt.getOrDefault(ActionEstadoEnum.EXECUTADA, 0L));
	}

	// ===== Programas / Subprogramas vs Instituições =====

	private List<ProgramEntity> getDashboardPrograms()
	{
		return visiblePrograms();
	}

	private List<SubprogramEntity> getDashboardSubprograms()
	{
		return visibleSubprograms(getDashboardPrograms());
	}

	private static String entityLabel(Object e)
	{
		if (e == null)
			return "-";
		try
		{
			java.lang.reflect.Method m = e.getClass().getMethod("getName");
			Object v = m.invoke(e);
			if (v != null && !String.valueOf(v).isBlank())
				return String.valueOf(v);
		} catch (Exception ignored)
		{
		}
		try
		{
			java.lang.reflect.Method m = e.getClass().getMethod("getDescription");
			Object v = m.invoke(e);
			if (v != null && !String.valueOf(v).isBlank())
				return String.valueOf(v);
		} catch (Exception ignored)
		{
		}
		return "-";
	}

	private static String entityCode(Object e)
	{
		if (e == null)
			return "-";
		try
		{
			java.lang.reflect.Method m = e.getClass().getMethod("getCode");
			Object v = m.invoke(e);
			if (v != null && !String.valueOf(v).isBlank())
				return String.valueOf(v);
		} catch (Exception ignored)
		{
		}
		return "-";
	}

	public long getTotalPrograms()
	{
		return getDashboardPrograms().size();
	}

	public long getTotalSubprograms()
	{
		return getDashboardSubprograms().size();
	}

	public List<ProgramSubprogramRow> getProgramSubprogramRows()
	{
		List<ProgramSubprogramRow> rows = new ArrayList<>();
		List<ProgramEntity> progs = getDashboardPrograms();
		List<SubprogramEntity> subs = getDashboardSubprograms();
		Map<String, ProgramSubprogramRow> byUgb = new LinkedHashMap<>();
		for (ProgramEntity p : progs)
		{
			if (p == null)
				continue;
			InstitutionEntity inst = p.getInstitution();
			String ugb = (inst != null && inst.getCode() != null) ? inst.getCode() : "-";
			String name = (inst != null && inst.getName() != null) ? inst.getName() : "-";
			ProgramSubprogramRow r = byUgb.computeIfAbsent(ugb, k ->
			{
				ProgramSubprogramRow nr = new ProgramSubprogramRow();
				nr.setInstitutionCode(ugb);
				nr.setInstitutionName(name);
				return nr;
			});
			r.setPrograms(r.getPrograms() + 1);
		}
		for (SubprogramEntity s : subs)
		{
			if (s == null || s.getProgram() == null || s.getProgram().getInstitution() == null)
				continue;
			InstitutionEntity inst = s.getProgram().getInstitution();
			String ugb = inst.getCode() != null ? inst.getCode() : "-";
			String name = inst.getName() != null ? inst.getName() : "-";
			ProgramSubprogramRow r = byUgb.computeIfAbsent(ugb, k ->
			{
				ProgramSubprogramRow nr = new ProgramSubprogramRow();
				nr.setInstitutionCode(ugb);
				nr.setInstitutionName(name);
				return nr;
			});
			r.setSubprograms(r.getSubprograms() + 1);
		}
		for (ProgramSubprogramRow r : byUgb.values())
		{
			r.setTotal(r.getPrograms() + r.getSubprograms());
			rows.add(r);
		}
		rows.sort((a, b) -> Long.compare(b.getTotal(), a.getTotal()));
		return rows;
	}

	public String getProgramSubprogramLabelsJson()
	{
		StringBuilder sb = new StringBuilder("[");
		List<ProgramSubprogramRow> rows = getProgramSubprogramRows();
		for (int i = 0; i < rows.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append("\"").append(escapeJson(rows.get(i).getInstitutionCode())).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getProgramsDataJson()
	{
		StringBuilder sb = new StringBuilder("[");
		List<ProgramSubprogramRow> rows = getProgramSubprogramRows();
		for (int i = 0; i < rows.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(rows.get(i).getPrograms());
		}
		sb.append("]");
		return sb.toString();
	}

	public String getSubprogramsDataJson()
	{
		StringBuilder sb = new StringBuilder("[");
		List<ProgramSubprogramRow> rows = getProgramSubprogramRows();
		for (int i = 0; i < rows.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			sb.append(rows.get(i).getSubprograms());
		}
		sb.append("]");
		return sb.toString();
	}

	public static class ProgramSubprogramRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String institutionCode;
		private String institutionName;
		private long programs;
		private long subprograms;
		private long total;

		public String getInstitutionCode()
		{
			return institutionCode;
		}

		public void setInstitutionCode(String v)
		{
			institutionCode = v;
		}

		public String getInstitutionName()
		{
			return institutionName;
		}

		public void setInstitutionName(String v)
		{
			institutionName = v;
		}

		public long getPrograms()
		{
			return programs;
		}

		public void setPrograms(long v)
		{
			programs = v;
		}

		public long getSubprograms()
		{
			return subprograms;
		}

		public void setSubprograms(long v)
		{
			subprograms = v;
		}

		public long getTotal()
		{
			return total;
		}

		public void setTotal(long v)
		{
			total = v;
		}
	}

	public List<ProgramSubprogramDetailRow> getProgramSubprogramDetailRows()
	{
		List<ProgramSubprogramDetailRow> rows = new ArrayList<>();
		List<SubprogramEntity> allSubs = getDashboardSubprograms();
		for (ProgramEntity prog : getDashboardPrograms())
		{
			if (prog == null)
				continue;
			InstitutionEntity inst = prog.getInstitution();
			String ugb = (inst != null && inst.getCode() != null) ? inst.getCode() : "-";
			String instName = (inst != null && inst.getName() != null) ? inst.getName() : "-";
			String progCode = entityCode(prog);
			String progName = entityLabel(prog);
			List<SubprogramEntity> subs = allSubs.stream()
					.filter(s -> s != null && s.getProgram() != null && prog.getId() != null && prog.getId().equals(s.getProgram().getId())).sorted((a, b) ->
					{
						String ca = entityCode(a);
						String cb = entityCode(b);
						return ca.compareTo(cb);
					}).collect(Collectors.toList());
			if (subs.isEmpty())
			{
				ProgramSubprogramDetailRow r = new ProgramSubprogramDetailRow();
				r.setInstitutionCode(ugb);
				r.setInstitutionName(instName);
				r.setProgramCode(progCode);
				r.setProgramName(progName);
				r.setSubprogramCode("-");
				r.setSubprogramName("-");
				rows.add(r);
				continue;
			}
			for (SubprogramEntity sub : subs)
			{
				ProgramSubprogramDetailRow r = new ProgramSubprogramDetailRow();
				r.setInstitutionCode(ugb);
				r.setInstitutionName(instName);
				r.setProgramCode(progCode);
				r.setProgramName(progName);
				r.setSubprogramCode(entityCode(sub));
				r.setSubprogramName(entityLabel(sub));
				rows.add(r);
			}
		}
		rows.sort((a, b) ->
		{
			int c = a.getInstitutionCode().compareTo(b.getInstitutionCode());
			if (c != 0)
				return c;
			c = a.getProgramCode().compareTo(b.getProgramCode());
			if (c != 0)
				return c;
			return a.getSubprogramCode().compareTo(b.getSubprogramCode());
		});
		return rows;
	}

	public static class ProgramSubprogramDetailRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String institutionCode;
		private String institutionName;
		private String programCode;
		private String programName;
		private String subprogramCode;
		private String subprogramName;

		public String getInstitutionCode()
		{
			return institutionCode;
		}

		public void setInstitutionCode(String v)
		{
			institutionCode = v;
		}

		public String getInstitutionName()
		{
			return institutionName;
		}

		public void setInstitutionName(String v)
		{
			institutionName = v;
		}

		public String getProgramCode()
		{
			return programCode;
		}

		public void setProgramCode(String v)
		{
			programCode = v;
		}

		public String getProgramName()
		{
			return programName;
		}

		public void setProgramName(String v)
		{
			programName = v;
		}

		public String getSubprogramCode()
		{
			return subprogramCode;
		}

		public void setSubprogramCode(String v)
		{
			subprogramCode = v;
		}

		public String getSubprogramName()
		{
			return subprogramName;
		}

		public void setSubprogramName(String v)
		{
			subprogramName = v;
		}

		public String getProgramLabel()
		{
			if ("-".equals(programCode) || "-".equals(programName))
				return programCode;
			return programCode + " - " + programName;
		}

		public String getSubprogramLabel()
		{
			if ("-".equals(subprogramCode) || "-".equals(subprogramName))
				return subprogramCode;
			return subprogramCode + " - " + subprogramName;
		}
	}

	private static int quarter(LocalDate d)
	{
		return d == null ? 0 : (d.getMonthValue() - 1) / 3;
	}

	public int getYearElapsed()
	{
		LocalDate t = LocalDate.now();
		if (year != t.getYear())
			return year < t.getYear() ? 100 : 0;
		return t.getDayOfYear() * 100 / t.lengthOfYear();
	}

	public String getPaceText()
	{
		BigDecimal total = budgetTotal != null ? budgetTotal : BigDecimal.ZERO;
		if (total.signum() == 0)
			return "Sem orçamento planificado para " + year + ".";
		int gap = executionRate - getYearElapsed();
		String base = "Decorreu " + getYearElapsed() + "% do ano. A execução está ";
		if (gap == 0)
			return base + "em linha com o calendário.";
		return base + Math.abs(gap) + " pontos " + (gap > 0 ? "acima" : "abaixo") + " do calendário.";
	}

	public List<Integer> getAvailableYears()
	{
		int c = LocalDate.now().getYear();
		return List.of(c - 2, c - 1, c);
	}

	public void setYear(int y)
	{
		year = y;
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


	public void openProvinceActions() {
		try {
			Map<String, String> params = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
			String num = params.get("province");
			selectedProvinceCode = normalizeProvinceCode(num);
			selectedProvinceName = provinceNameByCode(selectedProvinceCode);
			selectedProvinceActions = new ArrayList<>();
			if (selectedProvinceCode == null) return;
			List<ActionEntity> source = actions != null ? actions : Collections.emptyList();
			for (ActionEntity a : source) {
				if (a == null || a.getLocality() == null || a.getLocality().getCode() == null) continue;
				String code = a.getLocality().getCode().trim();
				if (code.length() >= 2 && selectedProvinceCode.equals(code.substring(0, 2))) {
					selectedProvinceActions.add(a);
				}
			}
		} catch (Exception e) {
			selectedProvinceActions = new ArrayList<>();
		}
	}

	private String normalizeProvinceCode(String num) {
		if (num == null) return null;
		String n = num.trim();
		if (n.isEmpty()) return null;
		if (n.length() == 1) return "0" + n;
		if (n.length() == 2) return n;
		if (n.length() > 2) return n.substring(0, 2);
		return n;
	}

	private String provinceNameByCode(String code) {
		if (code == null) return "Província";
		switch (code) {
			case "01": return "1 - Niassa";
			case "02": return "2 - Cabo Delgado";
			case "03": return "3 - Nampula";
			case "04": return "4 - Zambezia";
			case "05": return "5 - Tete";
			case "06": return "6 - Manica";
			case "07": return "7 - Sofala";
			case "08": return "8 - Inhambane";
			case "09": return "9 - Gaza";
			case "10": return "10 - Província de Maputo";
			case "11": return "11 - Cidade de Maputo";
			default: return "Província " + code;
		}
	}

	public String getSelectedProvinceCode() { return selectedProvinceCode; }
	public String getSelectedProvinceName() { return selectedProvinceName; }
	public List<ActionEntity> getSelectedProvinceActions() { return selectedProvinceActions; }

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

	// ===== Planificado vs Executado — totais por estado (heroPanel, sem cards novos) =====

	public long getPlannedActionsCount()
	{
		if (actions == null)
			return 0;
		return actions.stream().filter(a -> a != null && a.getEstado() == ActionEstadoEnum.PLANIFICADA).count();
	}

	public long getExecutedActionsCount()
	{
		if (actions == null)
			return 0;
		return actions.stream().filter(a -> a != null && a.getEstado() == ActionEstadoEnum.EXECUTADA).count();
	}

	public BigDecimal getPlannedActionsTotal()
	{
		return getBudgetTotal() != null ? getBudgetTotal() : BigDecimal.ZERO;
	}

	public BigDecimal getExecutedActionsTotal()
	{
		return getExecutedTotal() != null ? getExecutedTotal() : BigDecimal.ZERO;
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
		private final String title, institution, date, status;

		public RecentActivity(String t, String i, String d, String s)
		{
			title = t;
			institution = i;
			date = d;
			status = s;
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
		private final String name, description, icon, color;
		private final long count;

		public IndicatorBreakdown(int r, String n, long c, String d, String i, String col)
		{
			rank = r;
			name = n;
			count = c;
			description = d;
			icon = i;
			color = col;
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