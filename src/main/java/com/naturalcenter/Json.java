package com.naturalcenter;

import java.util.List;
import java.util.Map;

/** Convierte columnas de una consulta en arreglos de JavaScript para los gráficos (sin librerías). */
public final class Json {
	private Json() {
	}

	/** Arreglo con los valores de una columna: números sin comillas, textos escapados. */
	public static String columna(List<Map<String, Object>> filas, String campo) {
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < filas.size(); i++) {
			if (i > 0)
				sb.append(',');
			Object v = filas.get(i).get(campo);
			if (v instanceof Number n)
				sb.append(n);
			else
				sb.append(texto(String.valueOf(v)));
		}
		return sb.append(']').toString();
	}

	public static String texto(String s) {
		StringBuilder sb = new StringBuilder("\"");
		for (char c : s.toCharArray()) {
			switch (c) {
			case '"' -> sb.append("\\\"");
			case '\\' -> sb.append("\\\\");
			case '<' -> sb.append("\\u003c");
			case '>' -> sb.append("\\u003e");
			case '&' -> sb.append("\\u0026");
			case '\n' -> sb.append("\\n");
			case '\r' -> {
			}
			default -> sb.append(c);
			}
		}
		return sb.append('"').toString();
	}
}
