package com.naturalcenter.dao;

import com.naturalcenter.Db;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Usuarios del sistema (requerimientos 7 a 10): consulta por id, nombre o correo, listado, crear, modificar y activar o desactivar. */
public class UsuarioDao {
	public List<Map<String, Object>> listar(String q) {
		return Db.query("SELECT u.id,u.nombre,u.correo,u.rol,u.activo,u.telefono,s.nombre sucursal FROM usuario u LEFT JOIN sucursal s ON s.id=u.sucursal_id "
				+ "WHERE (?::text IS NULL OR u.id::text = ? OR u.nombre ILIKE '%'||?||'%' OR u.correo ILIKE '%'||?||'%') ORDER BY u.id", q, q, q, q);
	}

	public Map<String, Object> porId(Integer id) {
		if (id == null) return null;
		var f = Db.query("SELECT id,nombre,correo,rol,activo,telefono,direccion,sucursal_id FROM usuario WHERE id=?", id);
		return f.isEmpty() ? null : f.get(0);
	}

	private static String v(String s) { return s == null || s.isBlank() ? null : s.trim(); }

	private static void validar(String nombre, String correo, String telefono, String direccion) {
		if (nombre == null || nombre.isBlank() || nombre.length() > 80) throw new IllegalArgumentException("Escribe un nombre (máximo 80 caracteres).");
		if (correo == null || !correo.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || correo.length() > 100) throw new IllegalArgumentException("Escribe un correo válido.");
		if (telefono != null && !telefono.isBlank() && !telefono.matches("[0-9+ \\-()]{5,20}")) throw new IllegalArgumentException("El teléfono solo puede tener números, espacios, + y -.");
		if (direccion != null && direccion.length() > 120) throw new IllegalArgumentException("La dirección es muy larga (máximo 120 caracteres).");
	}

	public void crear(String nombre, String correo, String clave, String rol, Integer suc, String telefono) {
		validar(nombre, correo, telefono, null);
		if (clave == null || clave.length() < 6) throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
		if (!"ADMIN".equals(rol) && !"VENDEDOR".equals(rol)) throw new IllegalArgumentException("Rol no válido.");
		if ("VENDEDOR".equals(rol) && suc == null) throw new IllegalArgumentException("El vendedor necesita una sucursal.");
		try {
			Db.update("INSERT INTO usuario(nombre,correo,clave_hash,rol,sucursal_id,telefono) VALUES (?,?,?,?,?,?)", nombre.trim(), correo.trim(), Db.hash(clave), rol,
					"VENDEDOR".equals(rol) ? suc : null, v(telefono));
		} catch (RuntimeException e) {
			if (e.getCause() instanceof SQLException se && "23505".equals(se.getSQLState())) throw new IllegalArgumentException("Ese correo ya está registrado.");
			throw e;
		}
	}

	/** Modifica un administrador o vendedor. Un cliente se edita desde la pantalla de clientes. La clave solo cambia si se escribe una nueva. */
	public void modificar(int id, int quienEdita, String nombre, String correo, String telefono, String direccion, String rol, Integer suc, String clave) {
		validar(nombre, correo, telefono, direccion);
		var actual = porId(id);
		if (actual == null) throw new IllegalArgumentException("El usuario no existe.");
		if ("CLIENTE".equals(actual.get("rol"))) throw new IllegalArgumentException("Los clientes se editan desde la pantalla de clientes.");
		if (!"ADMIN".equals(rol) && !"VENDEDOR".equals(rol)) throw new IllegalArgumentException("Rol no válido.");
		if (id == quienEdita && !rol.equals(actual.get("rol"))) throw new IllegalArgumentException("No puedes cambiar tu propio rol.");
		if ("VENDEDOR".equals(rol) && suc == null) throw new IllegalArgumentException("El vendedor necesita una sucursal.");
		if (clave != null && !clave.isEmpty() && clave.length() < 6) throw new IllegalArgumentException("La contraseña nueva debe tener al menos 6 caracteres.");
		try {
			Db.update("UPDATE usuario SET nombre=?, correo=?, telefono=?, direccion=?, rol=?, sucursal_id=? WHERE id=?", nombre.trim(), correo.trim(), v(telefono), v(direccion), rol,
					"VENDEDOR".equals(rol) ? suc : null, id);
			if (clave != null && !clave.isEmpty()) Db.update("UPDATE usuario SET clave_hash=? WHERE id=?", Db.hash(clave), id);
		} catch (RuntimeException e) {
			if (e.getCause() instanceof SQLException se && "23505".equals(se.getSQLState())) throw new IllegalArgumentException("Ese correo ya está registrado.");
			throw e;
		}
	}

	public void cambiarEstado(int id, int quienEdita, boolean activar) {
		if (!activar && id == quienEdita) throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
		Db.update("UPDATE usuario SET activo=? WHERE id=?", activar, id);
		Db.update("UPDATE cliente SET activo=? WHERE usuario_id=?", activar, id);
	}
}
