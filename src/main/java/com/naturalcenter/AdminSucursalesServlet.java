package com.naturalcenter;

import com.naturalcenter.dao.SucursalDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Controlador de sucursales (solo ADMIN): lista, busca por id o nombre, crea, modifica y activa o desactiva. */
@WebServlet("/admin/sucursales")
public class AdminSucursalesServlet extends HttpServlet {
	private final SucursalDao dao = new SucursalDao();

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("lista", dao.listar(ReportesServlet.f(req.getParameter("q"))));
		if (req.getAttribute("ed") == null) req.setAttribute("ed", dao.porId(Db.toInt(req.getParameter("editar"))));
		req.getRequestDispatcher("/WEB-INF/jsp/admin-sucursales.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String a = req.getParameter("accion");
		Integer id = Db.toInt(req.getParameter("id"));
		try {
			switch (a == null ? "" : a) {
				case "crear" -> dao.crear(req.getParameter("nombre"), req.getParameter("ciudad"), req.getParameter("direccion"), req.getParameter("telefono"));
				case "modificar" -> {
					if (id == null) throw new IllegalArgumentException("Falta la sucursal.");
					dao.modificar(id, req.getParameter("nombre"), req.getParameter("ciudad"), req.getParameter("direccion"), req.getParameter("telefono"));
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
		res.sendRedirect("sucursales");
	}
}
