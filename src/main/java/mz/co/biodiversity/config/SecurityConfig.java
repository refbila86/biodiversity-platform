package mz.co.biodiversity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.session.HttpSessionEventPublisher;

import mz.co.biodiversity.security.LoginSuccessHandler;

@Configuration
public class SecurityConfig
{

	private final LoginSuccessHandler loginSuccessHandler;

	public SecurityConfig(LoginSuccessHandler loginSuccessHandler)
	{
		this.loginSuccessHandler = loginSuccessHandler;
	}

	// ===== Utilizadores Logados: regista as sessões no SessionRegistry =====
	// Sem estes 2 beans o LoggedUsersBean vem sempre vazio.
	@Bean
	public SessionRegistry sessionRegistry()
	{
		return new SessionRegistryImpl();
	}

	@Bean
	public HttpSessionEventPublisher httpSessionEventPublisher()
	{
		return new HttpSessionEventPublisher();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
	{

		// Inicializar o token CSRF imediatamente,
		// em vez de esperar pela renderização da página JSF.
		XorCsrfTokenRequestAttributeHandler csrfRequestHandler = new XorCsrfTokenRequestAttributeHandler();

		csrfRequestHandler.setCsrfRequestAttributeName(null);

		http
				// Autorização
				.authorizeHttpRequests(auth -> auth

						.requestMatchers(
								"/login.xhtml",
								"/session-terminated.xhtml",
								"/javax.faces.resource/**",
								"/jakarta.faces.resource/**",
								"/css/**",
								"/js/**",
								"/images/**").permitAll()

						// Utilizadores Logados: só entra quem está autenticado.
						// O bloqueio por admin 35A000141 é feito no LoggedUsersBean.checkAccess(),
						// porque o Spring não conhece o código UGB.
						.requestMatchers("/pages/administration/logged-users.xhtml").authenticated()

						.anyRequest().authenticated())

				// Sessões: regista quem está logado para o menu Utilizadores Logados
				.sessionManagement(session -> session
						.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
						.maximumSessions(-1)
						.expiredUrl("/session-terminated.xhtml")
						.sessionRegistry(sessionRegistry()))

				// Proteção CSRF
				.csrf(csrf -> csrf
						.csrfTokenRequestHandler(csrfRequestHandler)
						.ignoringRequestMatchers(
								"/dashboard.xhtml",
								"/pages/**",
								"/logout"))

				// Autenticação
				.formLogin(form -> form
						.loginPage("/login.xhtml")
						.loginProcessingUrl("/login")
						.usernameParameter("username")
						.passwordParameter("password")
						.successHandler(loginSuccessHandler)
						.failureUrl("/login.xhtml?error=true")
						.permitAll())

				// Logout
				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login.xhtml?logout=true")
						.invalidateHttpSession(true)
						.deleteCookies("JSESSIONID")
						.permitAll());

		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder()
	{
		return new BCryptPasswordEncoder();
	}
}