package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.AuditHistoryEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IAuditHistoryService;
import mz.co.biodiversity.service.IUserAccountService;

@Component
@Scope("view")
public class AuditHistoryBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final IAuditHistoryService service;
    private final IUserAccountService userAccountService;

    private List<AuditHistoryEntity> items = new ArrayList<>();
    private AuditHistoryEntity selected;
    private Map<Long, String> userNames = new LinkedHashMap<>();

    // filtros
    private String filterText;
    private String filterEntity;
    private String filterOperation;
    private Long filterUserId;
    private Date filterFrom;
    private Date filterTo;

    public AuditHistoryBean(IAuditHistoryService service, IUserAccountService userAccountService) {
        this.service = service;
        this.userAccountService = userAccountService;
    }

    @PostConstruct
    public void init() {
        loadUsers();
        refresh();
    }

    public void refresh() {
        try {
            OffsetDateTime from = toStartOfDay(filterFrom);
            OffsetDateTime to = toEndOfDay(filterTo);
            items = service.search(emptyToNull(filterEntity), emptyToNull(filterOperation), filterUserId, from, to, emptyToNull(filterText));
            if (items == null) items = new ArrayList<>();
        } catch (Exception e) {
            items = new ArrayList<>();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao carregar auditoria.", safe(e.getMessage())));
        }
    }

    public void clearFilters() {
        filterText = null;
        filterEntity = null;
        filterOperation = null;
        filterUserId = null;
        filterFrom = null;
        filterTo = null;
        refresh();
    }

    public void prepareView(AuditHistoryEntity item) {
        this.selected = item;
    }

    private void loadUsers() {
        userNames = new LinkedHashMap<>();
        try {
            List<UserAccountEntity> users = userAccountService.findAll();
            if (users != null) {
                for (UserAccountEntity u : users) {
                    if (u.getId() == null) continue;
                    String label = firstNonBlank(u.getName(), u.getUsername(), u.getEmail(), "Utilizador #" + u.getId());
                    String extra = firstNonBlank(u.getUsername(), u.getEmail(), null);
                    if (extra != null && !extra.equalsIgnoreCase(label)) {
                        label = label + " (" + extra + ")";
                    }
                    userNames.put(u.getId(), label);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public String resolveUser(AuditHistoryEntity item) {
        if (item == null || item.getUserId() == null) return "-";
        String name = userNames.get(item.getUserId());
        return name != null ? name : "Utilizador #" + item.getUserId();
    }

    public String formatDateTime(AuditHistoryEntity item) {
        if (item == null || item.getOperationAt() == null) return "-";
        try {
            return item.getOperationAt().atZoneSameInstant(ZoneId.systemDefault())
                    .toLocalDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        } catch (Exception e) {
            try {
                return item.getOperationAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            } catch (Exception ex) {
                return String.valueOf(item.getOperationAt());
            }
        }
    }

    public String shortValue(String value) {
        if (value == null) return "-";
        String v = value.replaceAll("\\s+", " ").trim();
        if (v.isEmpty()) return "-";
        return v.length() > 90 ? v.substring(0, 87) + "..." : v;
    }

    public String operationLabel(String op) {
        if (op == null) return "-";
        switch (op.trim().toUpperCase()) {
            case "CREATE": case "INSERT": return "Criação";
            case "UPDATE": return "Actualização";
            case "DELETE": case "REMOVE": return "Remoção";
            case "LOGIN": return "Login";
            case "LOGOUT": return "Logout";
            case "SESSION_TERMINATED":
            case "TERMINATE_SESSION": return "Sessão terminada";
            case "SESSION_TERMINATED_ALL":
            case "TERMINATE_ALL_SESSIONS": return "Sessões terminadas";
            default: return op;
        }
    }

    public String operationSeverity(String op) {
        if (op == null) return "info";
        switch (op.trim().toUpperCase()) {
            case "CREATE": case "INSERT": case "LOGIN": return "success";
            case "UPDATE": return "warn";
            case "DELETE": case "REMOVE":
            case "SESSION_TERMINATED": case "TERMINATE_SESSION":
            case "SESSION_TERMINATED_ALL": case "TERMINATE_ALL_SESSIONS":
            case "LOGOUT": return "danger";
            default: return "info";
        }
    }

    public String entityLabel(String entity) {
        if (entity == null || entity.isBlank()) return "-";
        // torna "ActionEntity" / "action" legível
        String e = entity.trim();
        if (e.endsWith("Entity")) e = e.substring(0, e.length() - "Entity".length());
        // separa camelCase
        e = e.replaceAll("([a-z])([A-Z])", "$1 $2");
        e = e.replace('_', ' ').trim();
        return e;
    }

    public List<String> getEntityOptions() {
        try {
            Set<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (AuditHistoryEntity e : service.findAll()) {
                if (e.getEntityName() != null && !e.getEntityName().isBlank()) set.add(e.getEntityName().trim());
            }
            // garante algumas opções úteis mesmo sem dados
            set.add("UserSession");
            return new ArrayList<>(set);
        } catch (Exception e) {
            List<String> fallback = new ArrayList<>();
            fallback.add("UserSession");
            return fallback;
        }
    }

    public List<String> getOperationOptions() {
        List<String> ops = new ArrayList<>();
        ops.add("CREATE");
        ops.add("UPDATE");
        ops.add("DELETE");
        ops.add("LOGIN");
        ops.add("LOGOUT");
        ops.add("SESSION_TERMINATED");
        ops.add("SESSION_TERMINATED_ALL");
        return ops;
    }

    public Map<Long, String> getUserOptions() {
        return userNames;
    }

    public long getTotalCount() { return items == null ? 0 : items.size(); }

    public long getTodayCount() {
        if (items == null) return 0;
        LocalDate today = LocalDate.now();
        return items.stream().filter(e -> {
            if (e.getOperationAt() == null) return false;
            LocalDate d = e.getOperationAt().atZoneSameInstant(ZoneId.systemDefault()).toLocalDate();
            return today.equals(d);
        }).count();
    }

    public long getDistinctUsersCount() {
        if (items == null) return 0;
        return items.stream().map(AuditHistoryEntity::getUserId).filter(x -> x != null).distinct().count();
    }

    public long getSessionEventsCount() {
        if (items == null) return 0;
        return items.stream().filter(e -> {
            String op = e.getOperation() == null ? "" : e.getOperation().toUpperCase();
            String en = e.getEntityName() == null ? "" : e.getEntityName().toUpperCase();
            return op.contains("SESSION") || op.contains("LOGIN") || op.contains("LOGOUT") || en.contains("SESSION");
        }).count();
    }

    private OffsetDateTime toStartOfDay(Date d) {
        if (d == null) return null;
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    private OffsetDateTime toEndOfDay(Date d) {
        if (d == null) return null;
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toOffsetDateTime();
    }

    private String emptyToNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }
    private String safe(String s) { return s == null ? "Erro inesperado." : s; }
    private String firstNonBlank(String... vals) {
        if (vals == null) return null;
        for (String v : vals) if (v != null && !v.isBlank()) return v.trim();
        return null;
    }

    // getters/setters
    public List<AuditHistoryEntity> getItems() { return items; }
    public AuditHistoryEntity getSelected() { return selected; }
    public void setSelected(AuditHistoryEntity selected) { this.selected = selected; }
    public String getFilterText() { return filterText; }
    public void setFilterText(String filterText) { this.filterText = filterText; }
    public String getFilterEntity() { return filterEntity; }
    public void setFilterEntity(String filterEntity) { this.filterEntity = filterEntity; }
    public String getFilterOperation() { return filterOperation; }
    public void setFilterOperation(String filterOperation) { this.filterOperation = filterOperation; }
    public Long getFilterUserId() { return filterUserId; }
    public void setFilterUserId(Long filterUserId) { this.filterUserId = filterUserId; }
    public Date getFilterFrom() { return filterFrom; }
    public void setFilterFrom(Date filterFrom) { this.filterFrom = filterFrom; }
    public Date getFilterTo() { return filterTo; }
    public void setFilterTo(Date filterTo) { this.filterTo = filterTo; }
}
