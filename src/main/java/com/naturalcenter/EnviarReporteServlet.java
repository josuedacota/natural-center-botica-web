package com.naturalcenter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** Envía por correo el reporte de ventas en PDF (admin: todas las sucursales; vendedor: la suya). */
@WebServlet({ "/admin/enviar-reporte", "/vendedor/enviar-reporte" })
public class EnviarReporteServlet extends HttpServlet {
	@SuppressWarnings("unchecked")
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
		String base = req.getServletPath().startsWith("/admin") ? "/admin/reportes" : "/vendedor/reportes";
		String volver = req.getContextPath() + base;
		String d = ReportesServlet.f(req.getParameter("desde")), h = ReportesServlet.f(req.getParameter("hasta"));
		String para = ReportesServlet.f(req.getParameter("correo"));
		var u = (Map<String, Object>) req.getSession().getAttribute("usuario");
		if (para == null) {
			var f = Db.query("SELECT correo FROM usuario WHERE id=?", u.get("id"));
			para = f.isEmpty() ? null : (String) f.get(0).get("correo");
		}
		String resultado;
		if (!Correo.configurado()) resultado = "nosmtp";
		else if (!Correo.valido(para)) resultado = "invalido";
		else {
			try {
				byte[] pdf = PdfInformes.ventas(getServletContext(), d, h, AdminPedidosServlet.sucursalDe(req));
				Correo.enviar(para, "Reporte de ventas - Natural Center + Botica",
						"Hola,\n\nAdjuntamos el reporte de ventas" + (d != null || h != null ? " del periodo " + (d == null ? "inicio" : d) + " a " + (h == null ? "hoy" : h) : "") + ".\n\nNatural Center + Botica",
						"reporte-ventas.pdf", pdf);
				resultado = "ok";
			} catch (Exception e) {
				System.err.println("[correo] Reporte no enviado: " + e.getMessage());
				resultado = "error";
			}
		}
		res.sendRedirect(volver + "?correo=" + resultado + (d == null ? "" : "&desde=" + java.net.URLEncoder.encode(d, "UTF-8"))
				+ (h == null ? "" : "&hasta=" + java.net.URLEncoder.encode(h, "UTF-8")));
	}
}
