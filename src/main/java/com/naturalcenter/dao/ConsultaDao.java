package com.naturalcenter.dao;

import com.naturalcenter.Db;
import java.util.List;
import java.util.Map;

/**
 * Consultas del sistema (requerimientos 45 a 54). Los pedidos CANCELADOS no cuentan como venta.
 * Todos los filtros son opcionales: fechas desde/hasta (texto AAAA-MM-DD o null) y sucursal (null = todas).
 */
public class ConsultaDao {
	private static final String FECHAS = "(?::date IS NULL OR p.fecha::date >= ?::date) AND (?::date IS NULL OR p.fecha::date <= ?::date)";
	private static final String SUCURSAL = "(?::int IS NULL OR p.sucursal_id = ?)";
	private static final String VENTA = "p.estado <> 'CANCELADO' AND p.activo AND ";

	/** Parámetros comunes en el orden en que aparecen FECHAS y SUCURSAL. */
	private static Object[] filtro(String d, String h, Integer suc) {
		return new Object[] { d, d, h, h, suc, suc };
	}

	/** 45: productos más vendidos en un rango de fechas. */
	public List<Map<String, Object>> productosMasVendidos(String d, String h, Integer suc) {
		return Db.query("SELECT pr.id, pr.nombre, SUM(dp.cantidad) unidades, SUM(dp.cantidad*dp.precio_unitario) valor "
				+ "FROM detalle_pedido dp JOIN pedido p ON p.id=dp.pedido_id JOIN producto pr ON pr.id=dp.producto_id "
				+ "WHERE " + VENTA + FECHAS + " AND " + SUCURSAL + " GROUP BY pr.id, pr.nombre ORDER BY unidades DESC, pr.nombre LIMIT 10",
				filtro(d, h, suc));
	}

	/** 46: ventas por sucursal. */
	public List<Map<String, Object>> ventasPorSucursal(String d, String h, Integer suc) {
		return Db.query("SELECT s.id, s.nombre sucursal, COUNT(p.id) pedidos, COALESCE(SUM(p.total),0) total FROM sucursal s "
				+ "LEFT JOIN pedido p ON p.sucursal_id=s.id AND p.estado <> 'CANCELADO' AND p.activo AND " + FECHAS
				+ " WHERE (?::int IS NULL OR s.id = ?) GROUP BY s.id, s.nombre ORDER BY total DESC", filtroSinSucursal(d, h, suc));
	}

	private static Object[] filtroSinSucursal(String d, String h, Integer suc) {
		return new Object[] { d, d, h, h, suc, suc };
	}

	/** 47: ventas por categoría. */
	public List<Map<String, Object>> ventasPorCategoria(String d, String h, Integer suc) {
		return Db.query("SELECT c.id, c.nombre categoria, SUM(dp.cantidad) unidades, SUM(dp.cantidad*dp.precio_unitario) valor "
				+ "FROM detalle_pedido dp JOIN pedido p ON p.id=dp.pedido_id JOIN producto pr ON pr.id=dp.producto_id JOIN categoria c ON c.id=pr.categoria_id "
				+ "WHERE " + VENTA + FECHAS + " AND " + SUCURSAL + " GROUP BY c.id, c.nombre ORDER BY valor DESC", filtro(d, h, suc));
	}

	/** 48: ventas por mes. */
	public List<Map<String, Object>> ventasPorMes(String d, String h, Integer suc) {
		return Db.query("SELECT to_char(date_trunc('month', p.fecha), 'YYYY-MM') mes, COUNT(*) pedidos, SUM(p.total) total FROM pedido p "
				+ "WHERE " + VENTA + FECHAS + " AND " + SUCURSAL + " GROUP BY 1 ORDER BY 1", filtro(d, h, suc));
	}

	/** 49: clientes que más compran. */
	public List<Map<String, Object>> clientesQueMasCompran(String d, String h, Integer suc) {
		return Db.query("SELECT u.id, u.nombre, u.correo, COUNT(p.id) pedidos, SUM(p.total) total FROM pedido p JOIN usuario u ON u.id=p.usuario_id "
				+ "WHERE " + VENTA + FECHAS + " AND " + SUCURSAL + " GROUP BY u.id, u.nombre, u.correo ORDER BY total DESC, u.nombre LIMIT 10",
				filtro(d, h, suc));
	}

	/** 50: productos agotados o con pocas existencias (5 unidades o menos) por sucursal. */
	public List<Map<String, Object>> pocasExistencias(Integer suc) {
		return Db.query("SELECT s.nombre sucursal, pr.id, pr.nombre producto, i.stock FROM inventario i JOIN producto pr ON pr.id=i.producto_id "
				+ "JOIN sucursal s ON s.id=i.sucursal_id WHERE pr.activo AND i.activo AND s.activo AND i.stock <= 5 AND (?::int IS NULL OR s.id = ?) "
				+ "ORDER BY i.stock, s.nombre, pr.nombre", suc, suc);
	}

	/** 51: pedidos según su estado (aquí sí se cuentan los cancelados). */
	public List<Map<String, Object>> pedidosPorEstado(String d, String h, Integer suc) {
		return Db.query("SELECT p.estado, COUNT(*) pedidos, COALESCE(SUM(p.total),0) total FROM pedido p WHERE p.activo AND " + FECHAS + " AND " + SUCURSAL
				+ " GROUP BY p.estado ORDER BY pedidos DESC", filtro(d, h, suc));
	}

	/** 52: pedidos por tipo de entrega (recoger o domicilio). */
	public List<Map<String, Object>> pedidosPorEntrega(String d, String h, Integer suc) {
		return Db.query("SELECT p.tipo_entrega entrega, COUNT(*) pedidos, COALESCE(SUM(p.total),0) total FROM pedido p WHERE " + VENTA + FECHAS + " AND " + SUCURSAL
				+ " GROUP BY p.tipo_entrega ORDER BY pedidos DESC", filtro(d, h, suc));
	}

	/** 53: productos con descuento vigente hoy. */
	public List<Map<String, Object>> productosConDescuento() {
		return Db.query("SELECT pr.id, pr.nombre, d.porcentaje, d.fecha_inicio, d.fecha_fin, pr.precio, ROUND(pr.precio*(100-d.porcentaje)/100.0,0) precio_final "
				+ "FROM descuento d JOIN producto pr ON pr.id=d.producto_id WHERE d.activo AND pr.activo AND CURRENT_DATE BETWEEN d.fecha_inicio AND d.fecha_fin "
				+ "ORDER BY d.porcentaje DESC, pr.nombre");
	}

	/** 54: pedidos de un cliente en un rango de fechas. */
	public List<Map<String, Object>> pedidosDeCliente(Integer cliente, String d, String h, Integer suc) {
		return Db.query("SELECT p.id, p.fecha, s.nombre sucursal, p.tipo_entrega, p.metodo_pago, p.estado, p.total FROM pedido p JOIN sucursal s ON s.id=p.sucursal_id "
				+ "WHERE p.activo AND p.usuario_id = ? AND " + FECHAS + " AND " + SUCURSAL + " ORDER BY p.id DESC", cliente, d, d, h, h, suc, suc);
	}

	/** Clientes para el selector de la consulta 54. */
	public List<Map<String, Object>> clientes() {
		return Db.query("SELECT u.id, u.nombre, u.correo FROM usuario u WHERE u.rol = 'CLIENTE' ORDER BY u.nombre");
	}
}
