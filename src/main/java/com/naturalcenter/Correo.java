package com.naturalcenter;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.net.ssl.*;

/**
 * Envío de correo con PDF adjunto por SMTP, sin librerías externas.
 * Se configura SOLO con variables de entorno (nunca en el código):
 * SMTP_HOST, SMTP_PORT (587 por defecto), SMTP_MODE (ssl | starttls | plain; por defecto según el puerto),
 * SMTP_USER, SMTP_PASS y SMTP_FROM (por defecto igual a SMTP_USER).
 * Si SMTP_HOST no está definido, el sistema funciona igual y simplemente no envía correos.
 */
public class Correo {
	private static final ExecutorService COLA = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "correo");
		t.setDaemon(true);
		return t;
	});

	private static String env(String k) {
		String v = System.getenv(k);
		return v == null || v.isBlank() ? null : v.trim();
	}

	public static boolean configurado() { return env("SMTP_HOST") != null; }

	/** Dirección razonable para un correo (sin saltos de línea ni espacios). */
	public static boolean valido(String c) {
		return c != null && c.length() <= 120 && c.matches("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
	}

	/** Envía en segundo plano. Un fallo se registra y nunca interrumpe a quien lo llamó. */
	public static void enviarAsync(String para, String asunto, String texto, String nombreAdjunto, java.util.function.Supplier<byte[]> pdf) {
		if (!configurado() || !valido(para)) return;
		COLA.submit(() -> {
			try {
				enviar(para, asunto, texto, nombreAdjunto, pdf.get());
			} catch (Throwable e) {
				System.err.println("[correo] No se pudo enviar a " + para + ": " + e.getMessage());
			}
		});
	}

	public static void enviar(String para, String asunto, String texto, String nombreAdjunto, byte[] pdf) throws IOException {
		String host = env("SMTP_HOST");
		if (host == null) throw new IOException("SMTP no configurado");
		if (!valido(para)) throw new IOException("Correo de destino no válido");
		int puerto = env("SMTP_PORT") == null ? 587 : Integer.parseInt(env("SMTP_PORT"));
		String modo = env("SMTP_MODE") != null ? env("SMTP_MODE").toLowerCase() : (puerto == 465 ? "ssl" : puerto == 587 ? "starttls" : "plain");
		String usuario = env("SMTP_USER"), clave = env("SMTP_PASS");
		String de = env("SMTP_FROM") != null ? env("SMTP_FROM") : usuario;
		if (de == null || !valido(de)) throw new IOException("SMTP_FROM no válido");

		Socket s = new Socket();
		s.connect(new InetSocketAddress(host, puerto), 10000);
		s.setSoTimeout(20000);
		try {
			if ("ssl".equals(modo)) s = tls(s, host, puerto);
			BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.US_ASCII));
			OutputStream out = s.getOutputStream();
			esperar(in, 220);
			cmd(out, in, "EHLO naturalcenter", 250);
			if ("starttls".equals(modo)) {
				cmd(out, in, "STARTTLS", 220);
				s = tls(s, host, puerto);
				in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.US_ASCII));
				out = s.getOutputStream();
				cmd(out, in, "EHLO naturalcenter", 250);
			}
			if (usuario != null && clave != null) {
				cmd(out, in, "AUTH LOGIN", 334);
				cmd(out, in, b64(usuario), 334);
				cmd(out, in, b64(clave), 235);
			}
			cmd(out, in, "MAIL FROM:<" + de + ">", 250);
			cmd(out, in, "RCPT TO:<" + para + ">", 250);
			cmd(out, in, "DATA", 354);
			out.write(mensaje(de, para, asunto, texto, nombreAdjunto, pdf).getBytes(StandardCharsets.US_ASCII));
			out.write("\r\n.\r\n".getBytes(StandardCharsets.US_ASCII));
			out.flush();
			esperar(in, 250);
			try { cmd(out, in, "QUIT", 221); } catch (IOException ignorar) { /* ya se envió */ }
		} finally {
			try { s.close(); } catch (IOException ignorar) { }
		}
	}

	private static Socket tls(Socket base, String host, int puerto) throws IOException {
		SSLSocket t = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(base, host, puerto, true);
		SSLParameters p = t.getSSLParameters();
		p.setEndpointIdentificationAlgorithm("HTTPS"); // valida que el certificado sea del servidor
		t.setSSLParameters(p);
		t.startHandshake();
		return t;
	}

	private static String b64(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }

	private static void cmd(OutputStream out, BufferedReader in, String linea, int esperado) throws IOException {
		out.write((linea + "\r\n").getBytes(StandardCharsets.US_ASCII));
		out.flush();
		esperar(in, esperado);
	}

	private static void esperar(BufferedReader in, int esperado) throws IOException {
		String l;
		do {
			l = in.readLine();
			if (l == null) throw new IOException("El servidor cerró la conexión");
		} while (l.length() > 3 && l.charAt(3) == '-');
		if (!l.startsWith(String.valueOf(esperado))) throw new IOException("Respuesta SMTP inesperada: " + l);
	}

	private static String limpio(String s) { return s == null ? "" : s.replaceAll("[\\r\\n]+", " ").trim(); }

	private static String lineas(byte[] datos) {
		String b = Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII)).encodeToString(datos);
		return b;
	}

	static String mensaje(String de, String para, String asunto, String texto, String nombreAdjunto, byte[] pdf) {
		String f = "nc" + Long.toHexString(System.nanoTime());
		String asuntoCod = "=?UTF-8?B?" + b64(limpio(asunto)) + "?=";
		StringBuilder m = new StringBuilder();
		m.append("From: ").append(limpio(de)).append("\r\n");
		m.append("To: ").append(limpio(para)).append("\r\n");
		m.append("Subject: ").append(asuntoCod).append("\r\n");
		m.append("MIME-Version: 1.0\r\n");
		m.append("Content-Type: multipart/mixed; boundary=\"").append(f).append("\"\r\n\r\n");
		m.append("--").append(f).append("\r\n");
		m.append("Content-Type: text/plain; charset=UTF-8\r\nContent-Transfer-Encoding: base64\r\n\r\n");
		m.append(lineas(texto.getBytes(StandardCharsets.UTF_8))).append("\r\n");
		m.append("--").append(f).append("\r\n");
		m.append("Content-Type: application/pdf; name=\"").append(limpio(nombreAdjunto)).append("\"\r\n");
		m.append("Content-Transfer-Encoding: base64\r\n");
		m.append("Content-Disposition: attachment; filename=\"").append(limpio(nombreAdjunto)).append("\"\r\n\r\n");
		m.append(lineas(pdf)).append("\r\n");
		m.append("--").append(f).append("--");
		return m.toString();
	}
}
