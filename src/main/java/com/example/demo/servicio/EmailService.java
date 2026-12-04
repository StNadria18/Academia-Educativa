package com.example.demo.servicio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.demo.modelo.Usuario;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // 1. Correo automático al registrar un usuario desde el panel Administrador
    public boolean enviarCorreoBienvenidaRegistro(Usuario u, String contrasenaPlana) {
        try {
            String seccionTexto = (u.getSeccion() != null)
                    ? u.getSeccion().getNombreSeccion()
                    : "Sin sección asignada";

            String cuerpo = "¡Hola " + u.getNombre() + "!\n\n"
                    + "Tu cuenta ha sido registrada exitosamente en el Sistema de Academia Institucional.\n\n"
                    + "=== TUS DATOS DE ACCESO Y REGISTRO ===\n"
                    + "• Código de Usuario: " + u.getCodigo() + "\n"
                    + "• DNI: " + (u.getDni() != null ? u.getDni() : "No registrado") + "\n"
                    + "• Nombres y Apellidos: " + u.getNombre() + "\n"
                    + "• Teléfono: " + (u.getTelefono() != null ? u.getTelefono() : "No registrado") + "\n"
                    + "• Rol Asignado: " + u.getRol() + "\n"
                    + "• Sección: " + seccionTexto + "\n"
                    + "• Correo Institucional: " + u.getCorreo() + "\n"
                    + "• Contraseña: " + contrasenaPlana + "\n\n"
                    + "Ya puedes ingresar al portal con tu correo institucional, contraseña y rol asignado.\n\n"
                    + "Atentamente,\n"
                    + "Administración - Academia Institucional";

            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente);
            mensaje.setTo(u.getCorreo());
            mensaje.setSubject("Registro Exitoso - Bienvenido a Academia Institucional");
            mensaje.setText(cuerpo);

            mailSender.send(mensaje);
            return true;
        } catch (Exception e) {
            System.err.println("Error al enviar correo de bienvenida: " + e.getMessage());
            return false;
        }
    }

    // 2. Correo de recuperación de contraseña (si también lo conservas)
    public void enviarTokenRecuperacion(Usuario u, String token) {
        String cuerpo = "Hola " + u.getNombre() + ",\n\n"
                + "Tu código de recuperación es: " + token + "\n"
                + "Tu Rol es: " + u.getRol() + "\n"
                + "Este código expira en 5 minutos.";

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(u.getCorreo());
        mensaje.setSubject("Código de recuperación - Academia Institucional");
        mensaje.setText(cuerpo);
        mailSender.send(mensaje);
    }


    // 3. Correo automático al eliminar un Estudiante o Docente desde el panel Administrador
    public boolean enviarCorreoEliminacionCuenta(Usuario u) {
        try {
            // Solo se envía si es Estudiante o Docente (no para Administrador)
            if (!"Estudiante".equalsIgnoreCase(u.getRol()) && !"Docente".equalsIgnoreCase(u.getRol())) {
                return false;
            }

            String seccionTexto = (u.getSeccion() != null)
                    ? u.getSeccion().getNombreSeccion()
                    : "Sin sección asignada";

            String cuerpo = "Hola " + u.getNombre() + ",\n\n"
                    + "Muchas gracias por formar parte de nuestra institución.\n"
                    + "Te informamos que tu cuenta en el Sistema de Academia Institucional ha sido eliminada por la administración.\n\n"
                    + "=== RESUMEN DE TU CUENTA DADA DE BAJA ===\n"
                    + "• Código de Usuario: " + u.getCodigo() + "\n"
                    + "• DNI: " + (u.getDni() != null ? u.getDni() : "No registrado") + "\n"
                    + "• Nombres y Apellidos: " + u.getNombre() + "\n"
                    + "• Teléfono: " + (u.getTelefono() != null ? u.getTelefono() : "No registrado") + "\n"
                    + "• Correo Institucional: " + u.getCorreo() + "\n"
                    + "• Rol que desempeñaste: " + u.getRol() + "\n"
                    + "• Sección: " + seccionTexto + "\n\n"
                    + "Agradecemos mucho tu compromiso y dedicación durante tu permanencia con nosotros. ¡Te deseamos muchos éxitos!\n\n"
                    + "Atentamente,\n"
                    + "Administración - Academia Institucional";

            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente);
            mensaje.setTo(u.getCorreo());
            mensaje.setSubject("Notificación de Baja de Cuenta - Muchas gracias por formar parte de la institución");
            mensaje.setText(cuerpo);

            mailSender.send(mensaje);
            return true;
        } catch (Exception e) {
            System.err.println("Error al enviar correo de eliminación: " + e.getMessage());
            return false;
        }
    }
}