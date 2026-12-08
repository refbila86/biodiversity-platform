package mz.co.biodiversity.service;

import java.util.regex.Pattern;

/**
 * Helper to split the 8-digit territory code PPDDPPLL into the code of each
 * level.
 */
public final class TerritoryCode
{

	public static final int LENGTH = 8;
	private static final Pattern DIGITS = Pattern.compile("\\d{" + LENGTH + "}");

	private TerritoryCode()
	{
	}

	public static boolean isValid(String code)
	{
		return code != null && DIGITS.matcher(code).matches();
	}

	public static String province(String code)
	{
		return code.substring(0, 2);
	}

	public static String district(String code)
	{
		return code.substring(0, 4);
	}

	public static String post(String code)
	{
		return code.substring(0, 6);
	}
}