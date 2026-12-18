package com.naturalcenter;

import com.naturalcenter.dao.UsuarioDao;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Controlador de usuarios (solo ADMIN): busca por id, nombre o correo; crea administradores y vendedores; los modifica y los activa o desactiva (nada se borra). */
@WebServlet("/admin/usuarios")
public class AdminUsuariosServlet extends HttpServlet {
	private final UsuarioDao dao = new UsuarioDao();

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setAttribute("usuarios", dao.listar(ReportesServlet.f(req.getParameter("q"))));
		req.setAttribute("sucursales", Db.sucursales());
		if (req.getAttribute("ed") == null) req.setAttribute("ed", dao.porId(Db.toInt(req.getParameter("editar"))));
		req.getRequestDispatcher("/WEB-INF/jsp/admin-usuarios.jsp").forward(req, res);
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String a = req.getParameter("accion");
		Integer id = Db.toInt(req.getParameter("id"));
		int yo = PedidoServlet.uid(req);
		try {
			switch (a == null ? "" : a) {
				case "crear" -> dao.crear(req.getParameter("nombre"), req.getParameter("correo"), req.getParameter("clave"), req.getParameter("rol"),
						Db.toInt(req.getParameter("sucursal_id")), req.getParameter("telefono"));
				case "modificar" -> {
					if (id == null) throw new IllegalArgumentException("Falta el usuario.");
					dao.modificar(id, yo, req.getParameter("nombre"), req.getParameter("correo"), req.getParameter("telefono"), req.getParameter("direccion"),
							req.getParameter("rol"), Db.toInt(req.getParameter("sucursal_id")), req.getParameter("clave"));
				}
				case "activar", "desactivar" -> {
					if (id != null) dao.cambiarEstado(id, yo, "activar".equals(a));
				}
				default -> { }
			}
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
			if ("modificar".equals(a)) req.setAttribute("ed", dao.porId(id));
			doGet(req, res);
			return;
		}
		res.sendRedirect("usuarios");
	}
}
