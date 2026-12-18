package com.naturalcenter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * Descarga de PDF. Cada ruta valida el rol dentro del servlet:
 * comprobante (cliente dueño, vendedor de la sucursal o admin), listado de productos y reporte de ventas (admin y vendedor).
 */
@WebServlet("/pdf/*")
public class PdfServlet extends HttpServlet {
	@SuppressWarnings("unchecked")
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
		var u = (Map<String, Object>) req.getSession().getAttribute("usuario");
		if (u == null) { res.sendRedirect(req.getContextPath() + "/login"); return; }
		String rol = String.valueOf(u.get("rol")), ruta = req.getPathInfo() == null ? "" : req.getPathInfo();
		boolean personal = "ADMIN".equals(rol) || "VENDEDOR".equals(rol);
		byte[] pdf;
		String nombre;
		switch (ruta) {
			case "/comprobante" -> {
				Integer id = Db.toInt(req.getParameter("id"));
				var fila = id == null ? java.util.List.<Map<String, Object>>of()
						: Db.query("SELECT usuario_id, sucursal_id FROM pedido WHERE id=?", id);
				if (fila.isEmpty()) { res.sendError(404); return; }
				int dueno = ((Number) fila.get(0).get("usuario_id")).intValue();
				int suc = ((Number) fila.get(0).get("sucursal_id")).intValue();
				boolean ok = "ADMIN".equals(rol) || ("CLIENTE".equals(rol) && dueno == ((Number) u.get("id")).intValue())
						|| ("VENDEDOR".equals(rol) && AdminPedidosServlet.sucursalDe(req) != null && AdminPedidosServlet.sucursalDe(req) == suc);
				if (!ok) { res.sendError(403); return; }
				pdf = PdfInformes.comprobante(getServletContext(), id);
				nombre = "comprobante-" + id + ".pdf";
			}
			case "/productos" -> {
				if (!personal) { res.sendError(403); return; }
				pdf = PdfInformes.productos(getServletContext(), AdminPedidosServlet.sucursalDe(req));
				nombre = "productos.pdf";
			}
			case "/ventas" -> {
				if (!personal) { res.sendError(403); return; }
				pdf = PdfInformes.ventas(getServletContext(), ReportesServlet.f(req.getParameter("desde")), ReportesServlet.f(req.getParameter("hasta")),
						AdminPedidosServlet.sucursalDe(req));
				nombre = "reporte-ventas.pdf";
			}
			default -> { res.sendError(404); return; }
		}
		res.setContentType("application/pdf");
		res.setHeader("Content-Disposition", "inline; filename=\"" + nombre + "\"");
		res.setContentLength(pdf.length);
		res.getOutputStream().write(pdf);
	}
}
