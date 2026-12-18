package com.naturalcenter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.regex.Pattern;

/**
 * Entrega las imágenes subidas por el administrador (/uploads/<uuid>.<ext>). Es
 * pública, como el catálogo.
 */
@WebServlet("/uploads/*")
public class SubidasServlet extends HttpServlet {
	private static final Pattern NOMBRE = Pattern.compile("^/[0-9a-f-]{36}\\.(jpg|png|gif|webp)$");

	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
		String info = req.getPathInfo();
		if (info == null || !NOMBRE.matcher(info).matches()) {
			res.sendError(404);
			return;
		}
		Path f = ImagenServlet.carpeta().resolve(info.substring(1));
		if (!Files.isRegularFile(f)) {
			res.sendError(404);
			return;
		}
		String ext = info.substring(info.lastIndexOf('.') + 1);
		res.setContentType(switch (ext) {
			case "jpg" -> "image/jpeg";
			case "png" -> "image/png";
			case "gif" -> "image/gif";
			default -> "image/webp";
		});
		res.setHeader("X-Content-Type-Options", "nosniff");
		res.setHeader("Cache-Control", "public, max-age=86400");
		res.setContentLengthLong(Files.size(f));
		Files.copy(f, res.getOutputStream());
	}
}
