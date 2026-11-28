package mz.co.biodiversity.model.enums;

public enum DimensionEnum {

    CRITICAL_ECOSYSTEMS("Ecossistemas críticos"),
    CONSERVATION_AREAS("Áreas de conservação"),
    THREATENED_ENDEMIC_SPECIES("Espécies ameaçadas e endémicas"),
    INVASIVE_SPECIES("Espécies invasoras"),
    POLLUTION_ECOSYSTEMS("Poluição e ecossistemas"),
    KNOWLEDGE_DATA("Conhecimento e dados"),
    SUPPLY_BUDGET("Fornecimento e orçamento"),
    GENDER_COMMUNITIES("Género e comunidades");

    private final String label;

    DimensionEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}