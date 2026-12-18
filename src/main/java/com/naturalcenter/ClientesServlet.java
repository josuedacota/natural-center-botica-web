package com.naturalcenter;

import com.naturalcenter.dao.ClienteDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Clientes. El ADMIN consulta, modifica y activa o desactiva (/admin/clientes).
 * El VENDEDOR solo consulta y busca (/vendedor/clientes).
 */
@WebServlet({ "/admin/clientes", "/vendedor/clientes" })
public class ClientesServlet extends HttpServlet {
	private final ClienteDao dao = new ClienteDao();

	private static boolean admin(HttpServletRequest r) { return r.getServletPath().startsWith("/admin"); }

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("base", req.getServletPath());
		req.setAttribute("lista", dao.listar(ReportesServlet.f(req.getParameter("q"))));
		if (admin(req) && req.getAttribute("ed") == null) req.setAttribute("ed", dao.porId(Db.toInt(req.getParameter("editar"))));
		req.getRequestDispatcher("/WEB-INF/jsp/clientes.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		if (!admin(req)) { res.sendError(405); return; }
		String a = req.getParameter("accion");
		Integer id = Db.toInt(req.getParameter("id"));
		try {
			switch (a == null ? "" : a) {
				case "modificar" -> {
					if (id == null) throw new IllegalArgumentException("Falta el cliente.");
					dao.modificar(id, req.getParameter("nombre"), req.getParameter("telefono"), req.getParameter("direccion"), req.getParameter("barrio"), req.getParameter("municipio"));
				}
				case "activar", "desactivar" -> {
					if (id != null) dao.cambiarEstado(id, "activar".equals(a));
				}
				default -> { }
			}
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
			if ("modificar".equals(a)) req.setAttribute("ed", dao.porId(id));
			doGet(req, res);
			return;
		}
		res.sendRedirect("clientes");
	}
}
