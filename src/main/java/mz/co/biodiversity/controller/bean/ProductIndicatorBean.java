package mz.co.biodiversity.controller.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;

import mz.co.biodiversity.service.IMeasureUnitService;
import mz.co.biodiversity.service.IProductIndicatorService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Component("productIndicatorBean")
@Scope("session")
public class ProductIndicatorBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private IProductIndicatorService service;

    @Autowired
    private IMeasureUnitService measureUnitService;

    @Autowired
    private LoggedUserBean loggedUserBean;

    @PersistenceContext
    private EntityManager entityManager;

    private List<ProductIndicatorEntity> items;
    private List<ProductIndicatorEntity> filteredItems;
    private List<MeasureUnitEntity> measureUnits;

    private ProductIndicatorEntity selected = new ProductIndicatorEntity();

    private Long id;

    // =====================================================
    // AUTORIZAÇÃO — regra central, no LoggedUserBean
    // Administrador da 35A000141 vê tudo e de todos.
    // Editor da 35A000141 e os demais vêem só deles.
    // =====================================================
//
//    private boolean isAdmin() {
//        return loggedUserBean != null && loggedUserBean.isLoggedAdmin();
//    }
    
    private boolean isAdmin()
   	{
   		if (loggedUserBean == null)
   			return false;

   		// Editor Institucional nunca vê tudo, mesmo da 35A000141
   		if (loggedUserBean.isEditorInstitucional())
   			return false;

   		// 1) Tem que ser da 35A000141
   		String code = loggedUserBean.getInstitutionCode();
   		if (code == null || !"35A000141".equals(code.trim().toUpperCase()))
   			return false;

   		// 2) E tem que ser Administrador
   		// Na tua BD o perfil do administrador é USER
   		String role = loggedUserBean.getLoggedRoleCode();
   		if (role == null)
   			return false;

   		role = role.trim().toUpperCase();
   		return role.equals("ADMINISTRADOR") || role.equals("ADMIN") || role.equals("USER");
   	}

    private Long getMyInstitutionId() {

        return loggedUserBean != null
                ? loggedUserBean.getInstitutionId()
                : null;
    }

    // =====================================================
    // INSTITUIÇÃO
    // =====================================================

    private InstitutionEntity getMyInstitution() {

        Long institutionId = getMyInstitutionId();

        if (institutionId == null)
            return null;

        return entityManager.getReference(
                InstitutionEntity.class,
                institutionId
        );
    }

    // institution_id é InstitutionEntity, no AbstractIndicatorEntity.
    // Não há getInstitution(). Sem unproxy.
    private Long getIndicatorInstitutionId(ProductIndicatorEntity indicator) {

        if (indicator == null || indicator.getInstitution_id() == null)
            return null;

        return indicator.getInstitution_id().getId();
    }

    private boolean belongsToMyInstitution(ProductIndicatorEntity indicator) {

        if (indicator == null)
            return false;

        if (isAdmin())
            return true;

        Long myId = getMyInstitutionId();

        return myId != null && myId.equals(getIndicatorInstitutionId(indicator));
    }

    // =====================================================
    // ANO
    // =====================================================

    public int getCurrentYear() {
        return Year.now().getValue();
    }

    // =====================================================
    // LISTAGEM
    // =====================================================

    public List<ProductIndicatorEntity> getItems() {

        List<ProductIndicatorEntity> all = service.findAll();

        if (all == null)
            all = new ArrayList<>();

        items = isAdmin()
                ? all
                : all.stream()
                     .filter(this::belongsToMyInstitution)
                     .toList();

        return items;
    }

    // =====================================================
    // UNIDADES DE MEDIDA
    // =====================================================

    public List<MeasureUnitEntity> getMeasureUnits() {

        if (measureUnits == null)
            measureUnits = measureUnitService.findAll();

        return measureUnits;
    }

    public void reloadMeasureUnits() {
        measureUnits = measureUnitService.findAll();
    }

    // =====================================================
    // TOTAIS
    // =====================================================

    public long getTotal() {
        return getItems().size();
    }

    public long getTotalActive() {

        return getItems().stream()
                .filter(i -> Boolean.TRUE.equals(i.getActive()))
                .count();
    }

    public long getTotalInactive() {

        return getItems().stream()
                .filter(i -> !Boolean.TRUE.equals(i.getActive()))
                .count();
    }

    // =====================================================
    // NOVO INDICADOR
    // =====================================================

    public void prepareNew() {

        selected = new ProductIndicatorEntity();

        selected.setActive(true);
        selected.setYear(getCurrentYear());

        if (getMyInstitutionId() == null) {

            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Erro",
                            "Utilizador sem instituição associada."
                    )
            );

            return;
        }

        // Sempre a minha instituição, administrador incluído.
        // Senão grava null e o editor da 35A000141 não vê o indicador.
        selected.setInstitution_id(getMyInstitution());

        reloadMeasureUnits();
    }

    // =====================================================
    // EDITAR
    // =====================================================

    public void prepareEdit(ProductIndicatorEntity product) {

        if (product == null || !belongsToMyInstitution(product))
            return;

        selected = product;

        // Preserva o ano original.
        reloadMeasureUnits();
    }

    // =====================================================
    // CARREGAR
    // =====================================================

    public void load() {

        if (id != null) {

            ProductIndicatorEntity found = service.findById(id);

            if (found != null && belongsToMyInstitution(found))
                selected = found;
        }
    }

    // =====================================================
    // GUARDAR
    // =====================================================

    public String save() {

        try {

            if (selected == null)
                throw new Exception("Indicador não seleccionado.");

            // Editar indicador de outra instituição: bloqueia pelo registo
            // da base, antes de forçar a minha instituição por cima
            if (selected.getId() != null) {
                ProductIndicatorEntity existing = service.findById(selected.getId());
                if (existing == null || !belongsToMyInstitution(existing))
                    throw new Exception("Este indicador não pertence à sua instituição.");
            }

            selected.setYear(getCurrentYear());

            if (selected.getActive() == null)
                selected.setActive(true);

            if (getMyInstitutionId() == null)
                throw new Exception("Utilizador sem instituição associada.");

            // Editor, mesmo da 35A000141, grava só pra sua instituição.
            // Administrador a criar sem instituição grava a dele, nunca null.
            if (!isAdmin() || selected.getInstitution_id() == null)
                selected.setInstitution_id(getMyInstitution());

            service.save(selected);

            items = null;
            filteredItems = null;
            measureUnits = null;

            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_INFO,
                            "Sucesso",
                            "Indicador de Produto guardado com sucesso."
                    )
            );

            return "/pages/indicators/product-indicator?faces-redirect=true";

        } catch (Exception e) {

            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Erro",
                            e.getMessage()
                    )
            );

            return null;
        }
    }

    // =====================================================
    // ELIMINAR
    // =====================================================

    public void delete(ProductIndicatorEntity product) {

        if (product == null || !belongsToMyInstitution(product))
            return;

        service.deleteById(product.getId());

        items = null;
        filteredItems = null;

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(
                        FacesMessage.SEVERITY_INFO,
                        "Removido",
                        "Indicador de Produto removido."
                )
        );
    }

    // =====================================================
    // GETTERS E SETTERS
    // =====================================================

    public List<ProductIndicatorEntity> getFilteredItems() {
        return filteredItems;
    }

    public void setFilteredItems(List<ProductIndicatorEntity> filteredItems) {
        this.filteredItems = filteredItems;
    }

    public ProductIndicatorEntity getSelected() {
        return selected;
    }

    public void setSelected(ProductIndicatorEntity selected) {
        this.selected = selected;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}