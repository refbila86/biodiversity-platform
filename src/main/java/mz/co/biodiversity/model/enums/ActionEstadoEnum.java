package mz.co.biodiversity.model.enums;

public enum ActionEstadoEnum
{

	CRIADA("CRIADA", "Criada"), 
	EM_CURSO("EM_CURSO", "Em curso"), 
	PLANIFICADA("PLANIFICADA", "Planificada"),
	ORÇAMENTADA("ORÇAMENTADA", "Orçamentada"), 
	ATRASADA("ATRASADA", "Atrasada"),
	EXECUTADA("EXECUTADA", "Executada"),
	CONCLUIDO("CONCLUIDO", "Concluído");

	private final String code;
	private final String label;

	ActionEstadoEnum(String code, String label)
	{
		this.code = code;
		this.label = label;
	}

	public String getCode()
	{
		return code;
	}

	public String getLabel()
	{
		return label;
	}

	public static ActionEstadoEnum fromCode(String code)
	{
		if (code == null)
		{
			return null;
		}
		for (ActionEstadoEnum e : values())
		{
			if (e.code.equalsIgnoreCase(code.trim()))
			{
				return e;
			}
		}
		return null;
	}
}