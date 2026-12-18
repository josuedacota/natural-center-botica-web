package com.naturalcenter.dao;

import com.naturalcenter.Db;
import java.util.List;
import java.util.Map;

/** Clientes (requerimientos 11 a 13): consulta por id, nombre o correo, listado, modificar y activar o desactivar. */
public class ClienteDao {
	private static final String BASE = "SELECT u.id, u.nombre, u.correo, u.telefono, u.direccion, c.barrio, c.municipio, c.fecha_registro, (u.activo AND c.activo) activo, "
			+ "(SELECT COUNT(*) FROM pedido p WHERE p.usuario_id=u.id AND p.activo) pedidos FROM usuario u JOIN cliente c ON c.usuario_id=u.id WHERE u.rol='CLIENTE' ";

	public List<Map<String, Object>> listar(String q) {
		return Db.query(BASE + "AND (?::text IS NULL OR u.id::text = ? OR u.nombre ILIKE '%'||?||'%' OR u.correo ILIKE '%'||?||'%') ORDER BY u.id", q, q, q, q);
	}

	public Map<String, Object> porId(Integer id) {
		if (id == null) return null;
		var f = Db.query(BASE + "AND u.id=?", id);
		return f.isEmpty() ? null : f.get(0);
	}

	public void modificar(int id, String nombre, String telefono, String direccion, String barrio, String municipio) {
		if (nombre == null || nombre.isBlank() || nombre.length() > 80) throw new IllegalArgumentException("Escribe el nombre del cliente (máximo 80 caracteres).");
		if (telefono != null && !telefono.isBlank() && !telefono.matches("[0-9+ \\-()]{5,20}")) throw new IllegalArgumentException("El teléfono solo puede tener números, espacios, + y -.");
		if ((direccion != null && direccion.length() > 120) || (barrio != null && barrio.length() > 60) || (municipio != null && municipio.length() > 60))
			throw new IllegalArgumentException("Alguno de los textos es demasiado largo.");
		if (porId(id) == null) throw new IllegalArgumentException("El cliente no existe.");
		Db.update("UPDATE usuario SET nombre=?, telefono=?, direccion=? WHERE id=? AND rol='CLIENTE'", nombre.trim(), v(telefono), v(direccion), id);
		Db.update("UPDATE cliente SET barrio=?, municipio=? WHERE usuario_id=?", v(barrio), v(municipio), id);
	}

	/** Desactivar un cliente no borra su historial; solo le impide iniciar sesión. */
	public void cambiarEstado(int id, boolean activar) {
		Db.update("UPDATE usuario SET activo=? WHERE id=? AND rol='CLIENTE'", activar, id);
		Db.update("UPDATE cliente SET activo=? WHERE usuario_id=?", activar, id);
	}

	private static String v(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
