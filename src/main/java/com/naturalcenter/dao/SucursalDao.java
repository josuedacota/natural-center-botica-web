package com.naturalcenter.dao;

import com.naturalcenter.Db;
import java.util.List;
import java.util.Map;

/** Sucursales (requerimientos 14 a 16): consulta por id o nombre, listado, crear, modificar y activar o desactivar. */
public class SucursalDao {
	public List<Map<String, Object>> listar(String q) {
		return Db.query("SELECT * FROM sucursal WHERE (?::text IS NULL OR id::text = ? OR nombre ILIKE '%'||?||'%' OR ciudad ILIKE '%'||?||'%') ORDER BY id", q, q, q, q);
	}

	public Map<String, Object> porId(Integer id) {
		if (id == null) return null;
		var f = Db.query("SELECT * FROM sucursal WHERE id=?", id);
		return f.isEmpty() ? null : f.get(0);
	}

	private static void validar(String nombre, String ciudad, String direccion, String telefono) {
		if (nombre == null || nombre.isBlank() || nombre.length() > 60) throw new IllegalArgumentException("Escribe el nombre de la sucursal (máximo 60 caracteres).");
		if (ciudad == null || ciudad.isBlank() || ciudad.length() > 40) throw new IllegalArgumentException("Escribe la ciudad (máximo 40 caracteres).");
		if (direccion != null && direccion.length() > 120) throw new IllegalArgumentException("La dirección es muy larga (máximo 120 caracteres).");
		if (telefono != null && !telefono.isBlank() && !telefono.matches("[0-9+ \\-()]{5,20}")) throw new IllegalArgumentException("El teléfono solo puede tener números, espacios, + y -.");
	}

	public void crear(String nombre, String ciudad, String direccion, String telefono) {
		validar(nombre, ciudad, direccion, telefono);
		Db.update("INSERT INTO sucursal(nombre,ciudad,direccion,telefono) VALUES (?,?,?,?)", nombre.trim(), ciudad.trim(), vacio(direccion), vacio(telefono));
	}

	public void modificar(int id, String nombre, String ciudad, String direccion, String telefono) {
		validar(nombre, ciudad, direccion, telefono);
		if (Db.update("UPDATE sucursal SET nombre=?, ciudad=?, direccion=?, telefono=? WHERE id=?", nombre.trim(), ciudad.trim(), vacio(direccion), vacio(telefono), id) == 0)
			throw new IllegalArgumentException("La sucursal no existe.");
	}

	/** Desactivar no borra nada. Se bloquea si hay vendedores activos o pedidos en curso en la sucursal. */
	public void cambiarEstado(int id, boolean activar) {
		if (!activar) {
			long vend = ((Number) Db.query("SELECT COUNT(*) n FROM usuario WHERE sucursal_id=? AND activo AND rol='VENDEDOR'", id).get(0).get("n")).longValue();
			if (vend > 0) throw new IllegalArgumentException("No se puede desactivar: tiene vendedores activos. Desactívalos o pásalos a otra sucursal.");
			long ped = ((Number) Db.query("SELECT COUNT(*) n FROM pedido WHERE sucursal_id=? AND estado IN ('PENDIENTE','LISTO') AND activo", id).get(0).get("n")).longValue();
			if (ped > 0) throw new IllegalArgumentException("No se puede desactivar: tiene pedidos pendientes o listos por despachar.");
		}
		Db.update("UPDATE sucursal SET activo=? WHERE id=?", activar, id);
	}

	private static String vacio(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
