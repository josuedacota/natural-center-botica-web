package com.naturalcenter;

import com.naturalcenter.dao.ConsultaDao;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Consultas y estadísticas (requerimientos 45 a 57): tablas y gráficos de barras, circular y de líneas.
 * El ADMIN ve todas las sucursales (/admin/consultas); el VENDEDOR solo la suya (/vendedor/consultas).
 */
@WebServlet({ "/admin/consultas", "/vendedor/consultas" })
public class ConsultasServlet extends HttpServlet {
	private final ConsultaDao dao = new ConsultaDao();

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		String desde = ReportesServlet.f(req.getParameter("desde")), hasta = ReportesServlet.f(req.getParameter("hasta"));
		Integer suc = AdminPedidosServlet.sucursalDe(req); // null = administrador
		Integer cliente = Db.toInt(req.getParameter("cliente"));
		req.setAttribute("base", req.getServletPath());
		try {
			List<Map<String, Object>> top = dao.productosMasVendidos(desde, hasta, suc);
			List<Map<String, Object>> cat = dao.ventasPorCategoria(desde, hasta, suc);
			List<Map<String, Object>> mes = dao.ventasPorMes(desde, hasta, suc);
			req.setAttribute("q45", top);
			req.setAttribute("q46", dao.ventasPorSucursal(desde, hasta, suc));
			req.setAttribute("q47", cat);
			req.setAttribute("q48", mes);
			req.setAttribute("q49", dao.clientesQueMasCompran(desde, hasta, suc));
			req.setAttribute("q50", dao.pocasExistencias(suc));
			req.setAttribute("q51", dao.pedidosPorEstado(desde, hasta, suc));
			req.setAttribute("q52", dao.pedidosPorEntrega(desde, hasta, suc));
			req.setAttribute("q53", dao.productosConDescuento());
			req.setAttribute("clientes", dao.clientes());
			if (cliente != null)
				req.setAttribute("q54", dao.pedidosDeCliente(cliente, desde, hasta, suc));
			// datos de los tres gráficos (barras, circular y líneas)
			req.setAttribute("g45x", Json.columna(top, "nombre"));
			req.setAttribute("g45y", Json.columna(top, "unidades"));
			req.setAttribute("g47x", Json.columna(cat, "categoria"));
			req.setAttribute("g47y", Json.columna(cat, "valor"));
			req.setAttribute("g48x", Json.columna(mes, "mes"));
			req.setAttribute("g48y", Json.columna(mes, "total"));
		} catch (RuntimeException e) {
			req.setAttribute("error", "Revisa las fechas: el rango no es válido.");
		}
		req.getRequestDispatcher("/WEB-INF/jsp/consultas.jsp").forward(req, res);
	}
}
