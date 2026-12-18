package com.naturalcenter;

import com.naturalcenter.dao.ConsultaDao;
import jakarta.servlet.ServletContext;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Arma los PDF del sistema (comprobante, listado de productos y reporte de ventas) con el generador {@link Pdf}. */
public class PdfInformes {
	private static final DecimalFormat DINERO = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(new Locale("es", "CO")));

	public static String plata(Object v) {
		if (v == null) return "$ 0";
		return "$ " + DINERO.format(new BigDecimal(v.toString()).setScale(0, java.math.RoundingMode.HALF_UP));
	}

	static String txt(Object o) { return o == null ? "" : o.toString(); }

	static String fecha(Object o) {
		if (o instanceof java.sql.Timestamp t) return t.toLocalDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
		return txt(o);
	}

	static String pago(Object o) {
		return switch (txt(o)) {
			case "EFECTIVO" -> "Efectivo";
			case "TRANSFERENCIA" -> "Transferencia";
			case "TARJETA" -> "Tarjeta";
			default -> "No registrado";
		};
	}

	static String descuento(Object pct) {
		if (pct == null || new BigDecimal(pct.toString()).signum() == 0) return "-";
		return new BigDecimal(pct.toString()).stripTrailingZeros().toPlainString() + "%";
	}

	static String entrega(Object o) { return "DOMICILIO".equals(txt(o)) ? "Domicilio" : "Recoger en sucursal"; }

	static Pdf nuevo(ServletContext ctx) {
		Pdf pdf = new Pdf("Natural Center + Botica");
		try (InputStream in = ctx.getResourceAsStream("/img/logo-natural-center-sm.jpg")) {
			if (in != null) pdf.logo(in.readAllBytes());
		} catch (Exception e) {
			// sin logo el PDF sigue siendo válido
		}
		return pdf;
	}

	/** Comprobante de un pedido. Devuelve null si el pedido no existe. */
	public static byte[] comprobante(ServletContext ctx, int pedidoId) {
		var ped = Db.query("SELECT p.*, s.nombre sucursal, u.nombre cliente, u.correo, u.telefono FROM pedido p JOIN sucursal s ON s.id=p.sucursal_id "
				+ "JOIN usuario u ON u.id=p.usuario_id WHERE p.id=?", pedidoId);
		if (ped.isEmpty()) return null;
		var p = ped.get(0);
		var det = Db.query("SELECT pr.nombre, dp.cantidad, dp.precio_unitario, dp.porcentaje_descuento FROM detalle_pedido dp JOIN producto pr ON pr.id=dp.producto_id "
				+ "WHERE dp.pedido_id=? ORDER BY dp.id", pedidoId);
		Pdf pdf = nuevo(ctx).titulo("Comprobante de pedido #" + pedidoId);
		pdf.dato("Fecha", fecha(p.get("fecha")));
		pdf.dato("Cliente", txt(p.get("cliente")) + " (" + txt(p.get("correo")) + ")");
		pdf.dato("Sucursal", txt(p.get("sucursal")));
		pdf.dato("Entrega", entrega(p.get("tipo_entrega")));
		if ("DOMICILIO".equals(txt(p.get("tipo_entrega")))) pdf.dato("Dirección", txt(p.get("direccion_entrega")));
		pdf.dato("Método de pago", pago(p.get("metodo_pago")));
		pdf.dato("Estado", txt(p.get("estado")));
		pdf.seccion("Productos");
		List<String[]> filas = new ArrayList<>();
		for (var d : det) {
			BigDecimal pu = (BigDecimal) d.get("precio_unitario");
			int cant = ((Number) d.get("cantidad")).intValue();
			Object pct = d.get("porcentaje_descuento");
			String desc = descuento(pct);
			filas.add(new String[] { txt(d.get("nombre")), String.valueOf(cant), plata(pu), desc, plata(pu.multiply(BigDecimal.valueOf(cant))) });
		}
		filas.add(new String[] { "Total", "", "", "", plata(p.get("total")) });
		pdf.tabla(new String[] { "Producto", "Cant.", "Precio", "Desc.", "Subtotal" }, new float[] { 240, 45, 80, 50, 80 },
				new boolean[] { false, true, true, true, true }, filas, true);
		pdf.espacio(8);
		if ("TRANSFERENCIA".equals(txt(p.get("metodo_pago")))) pdf.nota("La sucursal te confirma los datos para realizar la transferencia.");
		pdf.nota("Gracias por tu compra en Natural Center + Botica.");
		return pdf.bytes();
	}

	/** Listado de productos con precio, descuento vigente y existencias. */
	public static byte[] productos(ServletContext ctx, Integer suc) {
		var lista = Db.query(Db.PROD + "WHERE p.activo ORDER BY c.nombre, p.nombre");
		var inv = Db.query("SELECT i.producto_id, s.id sid, s.ciudad nombre, i.stock FROM inventario i JOIN sucursal s ON s.id=i.sucursal_id WHERE i.activo AND s.activo ORDER BY s.id");
		Map<Object, Map<Object, Object>> porProd = new HashMap<>();
		List<String> sucursales = new ArrayList<>();
		for (var r : inv) {
			porProd.computeIfAbsent(r.get("producto_id"), k -> new LinkedHashMap<>()).put(r.get("nombre"), r.get("stock"));
			if (!sucursales.contains(txt(r.get("nombre")))) sucursales.add(txt(r.get("nombre")));
		}
		Pdf pdf = nuevo(ctx).titulo("Listado de productos");
		pdf.dato("Fecha", fecha(new java.sql.Timestamp(System.currentTimeMillis())));
		pdf.dato("Productos activos", String.valueOf(lista.size()));
		List<String> enc = new ArrayList<>(List.of("Producto", "Categoría", "Precio", "Desc."));
		enc.addAll(sucursales);
		float[] an = new float[enc.size()];
		boolean[] der = new boolean[enc.size()];
		an[0] = 155; an[1] = 95; an[2] = 65; an[3] = 40;
		float resto = 495 - 355;
		for (int i = 4; i < an.length; i++) { an[i] = resto / (an.length - 4); der[i] = true; }
		der[2] = true; der[3] = true;
		List<String[]> filas = new ArrayList<>();
		for (var p : lista) {
			List<String> f = new ArrayList<>();
			f.add(txt(p.get("nombre")));
			f.add(txt(p.get("categoria")));
			f.add(plata(p.get("precio_final")));
			Object pct = p.get("descuento_pct");
			f.add(descuento(pct));
			var m = porProd.getOrDefault(p.get("id"), Map.of());
			for (String s : sucursales) f.add(txt(m.getOrDefault(s, "-")));
			filas.add(f.toArray(new String[0]));
		}
		pdf.tabla(enc.toArray(new String[0]), an, der, filas, false);
		return pdf.bytes();
	}

	/** Reporte de ventas del rango y la sucursal indicados (null = todas). */
	public static byte[] ventas(ServletContext ctx, String desde, String hasta, Integer suc) {
		ConsultaDao dao = new ConsultaDao();
		var porSuc = dao.ventasPorSucursal(desde, hasta, suc);
		var top = dao.productosMasVendidos(desde, hasta, suc);
		var porMes = dao.ventasPorMes(desde, hasta, suc);
		Pdf pdf = nuevo(ctx).titulo("Reporte de ventas");
		pdf.dato("Periodo", (desde == null ? "inicio" : desde) + "  a  " + (hasta == null ? "hoy" : hasta));
		pdf.dato("Alcance", suc == null ? "Todas las sucursales" : "Una sucursal");
		pdf.dato("Generado", fecha(new java.sql.Timestamp(System.currentTimeMillis())));
		pdf.nota("Los pedidos cancelados no se cuentan como venta.");
		pdf.seccion("Ventas por sucursal");
		List<String[]> a = new ArrayList<>();
		BigDecimal tot = BigDecimal.ZERO; int np = 0;
		for (var r : porSuc) {
			a.add(new String[] { txt(r.get("sucursal")), txt(r.get("pedidos")), plata(r.get("total")) });
			tot = tot.add(new BigDecimal(r.get("total").toString())); np += ((Number) r.get("pedidos")).intValue();
		}
		a.add(new String[] { "Total", String.valueOf(np), plata(tot) });
		pdf.tabla(new String[] { "Sucursal", "Pedidos", "Total" }, new float[] { 275, 90, 130 }, new boolean[] { false, true, true }, a, true);
		pdf.seccion("Ventas por mes");
		List<String[]> b = new ArrayList<>();
		for (var r : porMes) b.add(new String[] { txt(r.get("mes")), txt(r.get("pedidos")), plata(r.get("total")) });
		if (b.isEmpty()) pdf.nota("No hay ventas en este periodo.");
		else pdf.tabla(new String[] { "Mes", "Pedidos", "Total" }, new float[] { 275, 90, 130 }, new boolean[] { false, true, true }, b, false);
		pdf.seccion("Productos más vendidos");
		List<String[]> c = new ArrayList<>();
		for (var r : top) c.add(new String[] { txt(r.get("nombre")), txt(r.get("unidades")), plata(r.get("valor")) });
		if (c.isEmpty()) pdf.nota("No hay ventas en este periodo.");
		else pdf.tabla(new String[] { "Producto", "Unidades", "Valor" }, new float[] { 275, 90, 130 }, new boolean[] { false, true, true }, c, false);
		return pdf.bytes();
	}
}
