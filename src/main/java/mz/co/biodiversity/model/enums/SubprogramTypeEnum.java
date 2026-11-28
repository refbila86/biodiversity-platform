package mz.co.biodiversity.model.enums;

public enum SubprogramTypeEnum
{
	SECTORIAL("Sectorial"), TRANSVERSAL("Transversal");

	private final String label;

	SubprogramTypeEnum(String label) {
        this.label = label;
    }

	public String getLabel()
	{
		return label;
	}
}