package com.naturalcenter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

/**
 * Sube la imagen de un producto desde el panel de administración (solo ADMIN,
 * lo
 * garantiza AuthFilter). Guarda el archivo FUERA de la aplicación para que no
 * se
 * pierda al volver a desplegar y responde con la ruta que se guarda en
 * producto.imagen_url (por ejemplo "uploads/4f1c...jpg").
 */
@WebServlet("/admin/imagen")
@MultipartConfig(maxFileSize = ImagenServlet.MAX, maxRequestSize = ImagenServlet.MAX + 1024 * 1024)
public class ImagenServlet extends HttpServlet {
	static final long MAX = 5L * 1024 * 1024;

	/**
	 * Carpeta de imágenes subidas: variable UPLOAD_DIR o ~/natural-center-uploads.
	 */
	static Path carpeta() throws IOException {
		String v = System.getenv("UPLOAD_DIR");
		Path p = (v == null || v.isBlank()) ? Paths.get(System.getProperty("user.home"), "natural-center-uploads")
				: Paths.get(v);
		return Files.createDirectories(p);
	}

	/**
	 * Extensión según los primeros bytes del archivo (no se confía en el nombre ni
	 * en el tipo que manda el navegador).
	 */
	static String extension(byte[] b, int n) {
		if (n >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF)
			return "jpg";
		if (n >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G')
			return "png";
		if (n >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8')
			return "gif";
		if (n >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W' && b[9] == 'E'
				&& b[10] == 'B' && b[11] == 'P')
			return "webp";
		return null;
	}

	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		try {
			Part parte = req.getPart("archivo");
			if (parte == null || parte.getSize() == 0)
				throw new IllegalArgumentException("Elige una imagen.");
			if (parte.getSize() > MAX)
				throw new IllegalArgumentException("La imagen pesa más de 5 MB.");
			byte[] datos;
			try (InputStream in = parte.getInputStream()) {
				datos = in.readAllBytes();
			}
			String ext = extension(datos, datos.length);
			if (ext == null)
				throw new IllegalArgumentException("Usa una imagen JPG, PNG, WEBP o GIF.");
			String nombre = UUID.randomUUID() + "." + ext;
			Files.write(carpeta().resolve(nombre), datos);
			res.getWriter().write("{\"url\":\"uploads/" + nombre + "\"}");
		} catch (IllegalArgumentException e) {
			res.setStatus(400);
			res.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
		} catch (ServletException e) { // la petición no trae un archivo
			res.setStatus(400);
			res.getWriter().write("{\"error\":\"Elige una imagen.\"}");
		} catch (IllegalStateException e) { // Tomcat corta el archivo que supera el límite
			res.setStatus(400);
			res.getWriter().write("{\"error\":\"La imagen pesa más de 5 MB.\"}");
		} catch (Exception e) {
			res.setStatus(500);
			res.getWriter().write("{\"error\":\"No se pudo guardar la imagen. Intenta de nuevo.\"}");
		}
	}
}
