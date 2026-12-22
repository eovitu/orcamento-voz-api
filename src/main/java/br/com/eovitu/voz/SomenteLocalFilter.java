package br.com.eovitu.voz;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;
import java.util.Set;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * A API nao tem login porque so escuta em 127.0.0.1. Um site aberto no navegador ainda
 * alcanca esse endereco e poderia gastar a cota de IA, entao recusa Origin e Host de fora.
 */
@Component
public class SomenteLocalFilter extends OncePerRequestFilter {
    private static final Set<String> LOCAIS = Set.of("localhost", "127.0.0.1");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!LOCAIS.contains(request.getServerName()) || !origemLocal(request.getHeader(HttpHeaders.ORIGIN))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"erro\":\"Acesso permitido somente neste computador\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean origemLocal(String origem) {
        if (origem == null) return true;
        try {
            String host = URI.create(origem).getHost();
            return host != null && LOCAIS.contains(host);
        } catch (IllegalArgumentException erro) {
            return false;
        }
    }
}
