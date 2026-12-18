package com.naturalcenter.dao;

import com.naturalcenter.Db;
import java.util.List;
import java.util.Map;

/** Categorías de productos (requerimientos 17 a 19): consulta por id o nombre, listado, crear, modificar y activar o desactivar. */
public class CategoriaDao {
	public List<Map<String, Object>> listar(String q) {
		return Db.query("SELECT c.*, (SELECT COUNT(*) FROM producto p WHERE p.categoria_id=c.id AND p.activo) productos FROM categoria c "
				+ "WHERE (?::text IS NULL OR c.id::text = ? OR c.nombre ILIKE '%'||?||'%') ORDER BY c.id", q, q, q);
	}

	public Map<String, Object> porId(Integer id) {
		if (id == null) return null;
		var f = Db.query("SELECT * FROM categoria WHERE id=?", id);
		return f.isEmpty() ? null : f.get(0);
	}

	private static void validar(String nombre, String icono) {
		if (nombre == null || nombre.isBlank() || nombre.length() > 50) throw new IllegalArgumentException("Escribe el nombre de la categoría (máximo 50 caracteres).");
		if (icono != null && icono.length() > 8) throw new IllegalArgumentException("El icono es un emoji o texto corto (máximo 8 caracteres).");
	}

	public void crear(String nombre, String icono) {
		validar(nombre, icono);
		if (!Db.query("SELECT 1 FROM categoria WHERE lower(nombre)=lower(?)", nombre.trim()).isEmpty()) throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
		Db.update("INSERT INTO categoria(nombre,icono) VALUES (?,?)", nombre.trim(), icono == null || icono.isBlank() ? null : icono.trim());
	}

	public void modificar(int id, String nombre, String icono) {
		validar(nombre, icono);
		if (!Db.query("SELECT 1 FROM categoria WHERE lower(nombre)=lower(?) AND id<>?", nombre.trim(), id).isEmpty()) throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
		if (Db.update("UPDATE categoria SET nombre=?, icono=? WHERE id=?", nombre.trim(), icono == null || icono.isBlank() ? null : icono.trim(), id) == 0)
			throw new IllegalArgumentException("La categoría no existe.");
	}

	/** Desactivar no borra nada. Se bloquea si todavía tiene productos activos. */
	public void cambiarEstado(int id, boolean activar) {
		if (!activar) {
			long n = ((Number) Db.query("SELECT COUNT(*) n FROM producto WHERE categoria_id=? AND activo", id).get(0).get("n")).longValue();
			if (n > 0) throw new IllegalArgumentException("No se puede desactivar: tiene " + n + " producto(s) activo(s). Muévelos a otra categoría primero.");
		}
		Db.update("UPDATE categoria SET activo=? WHERE id=?", activar, id);
	}
}
