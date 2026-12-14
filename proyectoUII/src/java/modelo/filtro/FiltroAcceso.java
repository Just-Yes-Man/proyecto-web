package modelo.filtro;
import java.io.IOException;

import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

import modelo.jbs.Identificado;

public class FiltroAcceso implements Filter {
	FilterConfig config = null;
	ServletContext servletContext = null;
	@Inject
	private Identificado identificado;

	public void init(FilterConfig filterConfig) throws ServletException{
		config = filterConfig;
		servletContext = config.getServletContext();
	}
	
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
	throws IOException, ServletException{
		HttpServletRequest httpRequest = (HttpServletRequest)request;
		HttpServletResponse httpResponse = (HttpServletResponse)response;
		httpRequest.getSession();
		if (identificado == null || !identificado.isIdentificado()){
			httpResponse.sendRedirect("../index.xhtml");
		}else{
			chain.doFilter(request, response);
		}
	}

	public void destroy() {
	}


}
