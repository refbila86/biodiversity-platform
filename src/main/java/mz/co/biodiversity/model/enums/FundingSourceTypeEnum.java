package mz.co.biodiversity.model.enums;

public enum FundingSourceTypeEnum
{
	EXTERNO("Externo"), INTERNO("Interno");

	private final String label;

	private FundingSourceTypeEnum(String label)
	{
		this.label = label;
	}

	public String getLabel()
	{
		return label;
	}
}