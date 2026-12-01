package mz.co.biodiversity.controller.bean;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Properties;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component("versionBean")
@Scope("singleton")
public class VersionBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private String version = "1.0.0";
	private String build = "1";
	private String appName = "biodiversity-platform";

	@PostConstruct
	public void init()
	{
		try (InputStream in = getClass().getClassLoader().getResourceAsStream("version.properties"))
		{
			if (in != null)
			{
				Properties props = new Properties();
				props.load(in);
				version = props.getProperty("app.version", version);
				build = props.getProperty("app.build", build);
				appName = props.getProperty("app.name", appName);
			}
		} catch (IOException e)
		{
			// mantém os valores por defeito
		}
	}

	public String getVersion()
	{
		return version;
	}

	public String getBuild()
	{
		return build;
	}

	public String getAppName()
	{
		return appName;
	}

	public String getFullVersion()
	{
		return "v" + version + " (build " + build + ")";
	}
}