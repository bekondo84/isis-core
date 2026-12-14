package com.teratech.isis.config;

import com.teratech.config.TenantContext;
import com.teratech.utils.ApplicationConstans.Actions;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantInterceptorFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(TenantInterceptorFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String tenantId = request.getHeader(Actions.TENANT_HEADER);
            if (StringUtils.isNoneBlank(tenantId)) {
                TenantContext.setCurrentTenant(tenantId);
            }
            LOG.info("Current tenant is " + TenantContext.getCurrentTenant());
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            System.out.println("=== CRASH DANS LA REQUETE : " + e.getMessage());
            e.printStackTrace(); // Force l'affichage de la pile d'exécution
            throw e;
        }  finally {
            // Indispensable pour éviter qu'un thread Tomcat réutilisé ne garde l'ancien tenant
            TenantContext.clear();
        }

    }
//private static final String TENANT_HEADER = "X-Tenant-ID";

    /**
    @Override
    public void doFilter(ServletRequest request
            , ServletResponse response
            , FilterChain chain)  throws IOException, ServletException {

        try {
            setTenantHeader((HttpServletRequest) request);
            chain.doFilter(request, response);
        } catch (Exception e) {
            System.out.println("=== CRASH DANS LA REQUETE : " + e.getMessage());
            e.printStackTrace(); // Force l'affichage de la pile d'exécution
            throw e;
        } finally {
            // CRUCIAL : On vide le ThreadLocal à la fin de la requête pour éviter
            // que le thread réutilisé par Tomcat ne conserve le tenant d'un autre client.
            if (request.getAttribute("jakarta.servlet.error.exception") == null) {
                com.teratech.config.TenantContext.clear();
            }
        }
    }

    private static void setTenantHeader(HttpServletRequest httpRequest) {
        String tenantId = httpRequest.getHeader(TENANT_HEADER);

        if (tenantId != null && !tenantId.trim().isEmpty()) {
            // Nettoyage sommaire de la chaîne pour éviter des injections SQL dans le "SET search_path"
            String sanitizedTenant = tenantId.replaceAll("[^a-zA-Z0-9_]", "");
            com.teratech.config.TenantContext.setCurrentTenant(sanitizedTenant);
        } else {
            com.teratech.config.TenantContext.setCurrentTenant(com.teratech.config.TenantContext.DEFAULT_TENANT);
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
    */
}
