package pe.backus.retornos.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/** La autenticación es precondición de los casos protegidos: sin sesión se redirige al login. */
public class SesionInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if (req.getSession(false) != null && req.getSession(false).getAttribute("usuario") != null) return true;
        res.sendRedirect("/login");
        return false;
    }
}
