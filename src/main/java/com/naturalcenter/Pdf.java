package com.naturalcenter;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Generador de PDF mínimo (A4, texto, tablas y un logo JPEG) sin librerías externas.
 * Usa las fuentes estándar Helvetica y Helvetica-Bold, que todo lector de PDF trae.
 */
public class Pdf {
	private static final float ANCHO = 595, ALTO = 842, MARGEN = 50, PIE = 60;
	private static final Charset CP1252 = Charset.forName("windows-1252");
	/** Anchos de Helvetica (milésimas de em) para los caracteres ASCII 32 a 126. */
	private static final int[] W = { 278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278, 556, 556, 556, 556, 556, 556, 556, 556, 556,
			556, 278, 278, 584, 584, 584, 556, 1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667,
			944, 667, 667, 611, 278, 278, 278, 469, 556, 333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556, 556, 556, 333, 500, 278,
			556, 500, 722, 500, 500, 500, 334, 260, 334, 584 };

	private final List<StringBuilder> paginas = new ArrayList<>();
	private StringBuilder pag;
	private float y;
	private byte[] logo;
	private int logoAncho, logoAlto, logoComponentes;
	private final String pie;

	public Pdf(String pie) {
		this.pie = pie;
		nuevaPagina();
	}

	/** Logo JPEG que se dibuja arriba a la derecha de la primera página. Si el archivo no sirve, se omite. */
	public Pdf logo(byte[] jpeg) {
		try {
			BufferedImage im = ImageIO.read(new ByteArrayInputStream(jpeg));
			if (im != null && (im.getColorModel().getNumComponents() == 3 || im.getColorModel().getNumComponents() == 1)) {
				logo = jpeg;
				logoAncho = im.getWidth();
				logoAlto = im.getHeight();
				logoComponentes = im.getColorModel().getNumComponents();
				float h = 46, w = h * logoAncho / logoAlto;
				paginas.get(0).append(String.format(java.util.Locale.ROOT, "q %.1f 0 0 %.1f %.1f %.1f cm /Im1 Do Q\n", w, h, ANCHO - MARGEN - w, ALTO - MARGEN - h + 8));
			}
		} catch (IOException | RuntimeException e) {
			logo = null;
		}
		return this;
	}

	private void nuevaPagina() {
		pag = new StringBuilder();
		paginas.add(pag);
		y = ALTO - MARGEN;
	}

	private void asegurar(float alto) {
		if (y - alto < PIE)
			nuevaPagina();
	}

	// ---------- texto ----------
	static float ancho(String s, float tam, boolean negrita) {
		float t = 0;
		for (char c : Normalizer.normalize(s, Normalizer.Form.NFD).toCharArray()) {
			if (c >= 0x300 && c <= 0x36F)
				continue; // tildes sueltas
			t += (c >= 32 && c <= 126) ? W[c - 32] : 556;
		}
		return t * tam / 1000f * (negrita ? 1.07f : 1f);
	}

	private static String escapar(String s) {
		StringBuilder sb = new StringBuilder("(");
		for (byte b : s.getBytes(CP1252)) {
			int c = b & 0xFF;
			if (c == '(' || c == ')' || c == '\\')
				sb.append('\\').append((char) c);
			else if (c < 32 || c > 126)
				sb.append(String.format("\\%03o", c));
			else
				sb.append((char) c);
		}
		return sb.append(')').toString();
	}

	private void texto(float x, float yy, String s, float tam, boolean negrita, String color) {
		pag.append(String.format(java.util.Locale.ROOT, "BT %s rg /%s %.1f Tf %.1f %.1f Td %s Tj ET\n", color, negrita ? "F2" : "F1", tam, x, yy, escapar(s)));
	}

	private static String recortar(String s, float max, float tam, boolean negrita) {
		if (s == null)
			return "";
		if (ancho(s, tam, negrita) <= max)
			return s;
		while (s.length() > 1 && ancho(s + "...", tam, negrita) > max)
			s = s.substring(0, s.length() - 1);
		return s + "...";
	}

	public Pdf titulo(String s) {
		asegurar(34);
		y -= 22;
		texto(MARGEN, y, s, 20, true, "0.12 0.29 0.17");
		y -= 10;
		return this;
	}

	public Pdf seccion(String s) {
		asegurar(40);
		y -= 26;
		texto(MARGEN, y, s, 13, true, "0.12 0.29 0.17");
		y -= 6;
		return this;
	}

	/** "Etiqueta: valor" en una línea. */
	public Pdf dato(String etiqueta, String valor) {
		asegurar(16);
		y -= 15;
		texto(MARGEN, y, etiqueta + ":", 10, true, "0.2 0.2 0.2");
		texto(MARGEN + 105, y, recortar(valor, ANCHO - 2 * MARGEN - 105, 10, false), 10, false, "0 0 0");
		return this;
	}

	public Pdf nota(String s) {
		asegurar(16);
		y -= 16;
		texto(MARGEN, y, recortar(s, ANCHO - 2 * MARGEN, 9, false), 9, false, "0.4 0.4 0.4");
		return this;
	}

	public Pdf espacio(float h) {
		y -= h;
		return this;
	}

	/** Tabla con encabezado verde claro. anchos en puntos; derecha[i] alinea la columna a la derecha. */
	public Pdf tabla(String[] enc, float[] anchos, boolean[] derecha, List<String[]> filas, boolean ultimaEsTotal) {
		float total = 0;
		for (float a : anchos)
			total += a;
		fila(enc, anchos, derecha, true, true);
		if (filas.isEmpty()) {
			asegurar(18);
			y -= 16;
			texto(MARGEN + 6, y, "Sin datos.", 10, false, "0.4 0.4 0.4");
		}
		for (int i = 0; i < filas.size(); i++) {
			if (y - 20 < PIE) {
				nuevaPagina();
				fila(enc, anchos, derecha, true, true);
			}
			fila(filas.get(i), anchos, derecha, false, ultimaEsTotal && i == filas.size() - 1);
		}
		y -= 4;
		return this;
	}

	private void fila(String[] celdas, float[] anchos, boolean[] derecha, boolean encabezado, boolean negrita) {
		float alto = 20, total = 0;
		for (float a : anchos)
			total += a;
		y -= alto;
		if (encabezado)
			pag.append(String.format(java.util.Locale.ROOT, "0.91 0.95 0.90 rg %.1f %.1f %.1f %.1f re f\n", MARGEN, y, total, alto));
		else
			pag.append(String.format(java.util.Locale.ROOT, "0.86 0.90 0.85 RG 0.5 w %.1f %.1f m %.1f %.1f l S\n", MARGEN, y, MARGEN + total, y));
		float x = MARGEN;
		for (int i = 0; i < celdas.length; i++) {
			String t = recortar(celdas[i], anchos[i] - 10, 9.5f, negrita);
			float tx = derecha[i] ? x + anchos[i] - 5 - ancho(t, 9.5f, negrita) : x + 5;
			texto(tx, y + 6, t, 9.5f, negrita, "0 0 0");
			x += anchos[i];
		}
	}

	// ---------- archivo ----------
	public byte[] bytes() {
		ByteArrayOutputStream o = new ByteArrayOutputStream();
		List<Integer> pos = new ArrayList<>();
		int n = paginas.size();
		int primeraPagina = logo != null ? 6 : 5; // objetos 1..4 fijos; 5 = imagen (si hay)
		escribir(o, "%PDF-1.4\n");
		objeto(o, pos, 1, "<< /Type /Catalog /Pages 2 0 R >>");
		StringBuilder kids = new StringBuilder();
		for (int i = 0; i < n; i++)
			kids.append(primeraPagina + 2 * i + 1).append(" 0 R ");
		objeto(o, pos, 2, "<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>");
		objeto(o, pos, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
		objeto(o, pos, 4, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
		if (logo != null) {
			pos.add(o.size());
			escribir(o, "5 0 obj\n<< /Type /XObject /Subtype /Image /Width " + logoAncho + " /Height " + logoAlto + " /ColorSpace /"
					+ (logoComponentes == 1 ? "DeviceGray" : "DeviceRGB") + " /BitsPerComponent 8 /Filter /DCTDecode /Length " + logo.length + " >>\nstream\n");
			o.writeBytes(logo);
			escribir(o, "\nendstream\nendobj\n");
		}
		String recursos = "<< /Font << /F1 3 0 R /F2 4 0 R >>" + (logo != null ? " /XObject << /Im1 5 0 R >>" : "") + " >>";
		for (int i = 0; i < n; i++) {
			StringBuilder c = new StringBuilder(paginas.get(i));
			c.append(String.format(java.util.Locale.ROOT, "0.86 0.90 0.85 RG 0.5 w %.1f 48 m %.1f 48 l S\n", MARGEN, ANCHO - MARGEN));
			String p = pie + "  -  Página " + (i + 1) + " de " + n;
			c.append(String.format(java.util.Locale.ROOT, "BT 0.4 0.4 0.4 rg /F1 8.5 Tf %.1f 34 Td %s Tj ET\n", MARGEN, escapar(p)));
			byte[] cont = c.toString().getBytes(CP1252);
			pos.add(o.size());
			escribir(o, (primeraPagina + 2 * i) + " 0 obj\n<< /Length " + cont.length + " >>\nstream\n");
			o.writeBytes(cont);
			escribir(o, "endstream\nendobj\n");
			objeto(o, pos, primeraPagina + 2 * i + 1, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources " + recursos + " /Contents "
					+ (primeraPagina + 2 * i) + " 0 R >>");
		}
		int xref = o.size();
		escribir(o, "xref\n0 " + (pos.size() + 1) + "\n0000000000 65535 f \n");
		for (int p : pos)
			escribir(o, String.format("%010d 00000 n \n", p));
		escribir(o, "trailer\n<< /Size " + (pos.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
		return o.toByteArray();
	}

	private static void objeto(ByteArrayOutputStream o, List<Integer> pos, int num, String cuerpo) {
		pos.add(o.size());
		escribir(o, num + " 0 obj\n" + cuerpo + "\nendobj\n");
	}

	private static void escribir(ByteArrayOutputStream o, String s) {
		o.writeBytes(s.getBytes(CP1252));
	}
}
