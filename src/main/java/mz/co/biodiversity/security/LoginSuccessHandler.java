package mz.co.biodiversity.security;

import java.io.IOException;
import java.time.OffsetDateTime;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IAuditHistoryService;
import mz.co.biodiversity.service.IUserAccountService;

@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final IAuditHistoryService auditHistoryService;
    private final IUserAccountService userAccountService;

    public LoginSuccessHandler(IAuditHistoryService auditHistoryService, IUserAccountService userAccountService) {
        this.auditHistoryService = auditHistoryService;
        this.userAccountService = userAccountService;
        setDefaultTargetUrl("/dashboard.xhtml");
        setAlwaysUseDefaultTargetUrl(true);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws ServletException, IOException {
        try {
            String login = authentication != null ? authentication.getName() : null;
            UserAccountEntity user = null;
            if (login != null && !login.isBlank()) {
                user = userAccountService.findByEmail(login.trim()).orElse(null);
                if (user == null) {
                    user = userAccountService.findByUsername(login.trim()).orElse(null);
                }
            }
            if (user != null) {
                try {
                    user.setLast_login_at(OffsetDateTime.now());
                    userAccountService.save(user);
                } catch (Exception ignored) {
                    // não bloquear login
                }
                try {
                    String ip = request != null ? request.getRemoteAddr() : null;
                    String ua = request != null ? request.getHeader("User-Agent") : null;
                    String comment = "Login efectuado com sucesso." + (ip != null ? " IP: " + ip : "");
                    String detail = "username=" + safe(user.getUsername()) + ", email=" + safe(user.getEmail())
                            + (ua != null ? ", userAgent=" + abbreviate(ua, 180) : "");
                    auditHistoryService.record(user.getId(), "UserSession", String.valueOf(user.getId()), "LOGIN", null, detail, comment);
                } catch (Exception ignored) {
                    // não bloquear login
                }
            }
        } catch (Exception ignored) {
            // nunca bloquear autenticação
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }

    private String safe(String v) { return v == null ? "-" : v; }
    private String abbreviate(String v, int max) {
        if (v == null) return null;
        String t = v.trim();
        return t.length() <= max ? t : t.substring(0, max - 3) + "...";
    }
}
