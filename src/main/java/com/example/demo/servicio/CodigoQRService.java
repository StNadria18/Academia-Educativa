package com.example.demo.servicio;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.demo.modelo.Usuario;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

@Service
public class CodigoQRService {

    /**
     * Construye el texto que quedará dentro del QR.
     * Al escanearlo, el celular muestra directamente las notas (Nota 1, 2, 3 y Final).
     * Recibe los mismos datos que usa la tabla de "Mis Notas"
     * (lista de Map de InstitucionService.listarCursosConNotasEstudiante).
     */
    public String generarTextoCalificaciones(Usuario estudiante, String nombreSeccion,
                                             List<Map<String, Object>> cursos) {
        StringBuilder t = new StringBuilder();
        t.append("MIS CALIFICACIONES\n\n");
        t.append("ESTUDIANTE: ").append(estudiante.getNombre()).append("\n");
        t.append("CODIGO: ").append(estudiante.getCodigo()).append("\n");
        if (nombreSeccion != null) {
            t.append("SECCION: ").append(nombreSeccion).append("\n");
        }
        t.append("\n");

        double suma = 0;
        int cantidad = 0;

        for (Map<String, Object> c : cursos) {
            Object notaFinal = c.get("notaFinal");

            t.append("CURSO: ").append(c.get("nombreCurso")).append("\n");
            t.append("NOTA 1: ").append(c.get("nota1")).append("\n");
            t.append("NOTA 2: ").append(c.get("nota2")).append("\n");
            t.append("NOTA 3: ").append(c.get("nota3")).append("\n");
            t.append("NOTA FINAL: ").append(notaFinal).append("\n\n");

            // "Sin nota" es String: solo se promedian las notas numéricas
            if (notaFinal instanceof Number) {
                suma += ((Number) notaFinal).doubleValue();
                cantidad++;
            }
        }

        t.append("PROMEDIO GENERAL: ");
        if (cantidad > 0) {
            t.append(String.format(Locale.US, "%.2f", suma / cantidad));
        } else {
            t.append("Sin calificaciones");
        }
        return t.toString();
    }

    /** Genera la imagen PNG del QR y la devuelve en Base64. */
    public String generarQRBase64(String contenido) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 2);

            BitMatrix matriz = new QRCodeWriter()
                    .encode(contenido, BarcodeFormat.QR_CODE, 400, 400, hints);

            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return Base64.getEncoder().encodeToString(salida.toByteArray());
        } catch (WriterException | java.io.IOException e) {
            throw new RuntimeException("Error al generar el código QR", e);
        }
    }
}
