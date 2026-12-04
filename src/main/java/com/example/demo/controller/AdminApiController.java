package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import com.example.demo.modelo.Usuario;
import com.example.demo.servicio.EmailService;
import com.example.demo.servicio.InstitucionService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminApiController {

    private final InstitucionService service;
    private final EmailService emailService;
    private final String API_TOKEN = "914dbef8372327d4839a63dd83edebab38233f5ece768ea7c30fe5ecb8d3bae6";
    private final String API_URL = "https://apiperu.dev/api/dni";

    public AdminApiController(InstitucionService service, EmailService emailService) {
        this.service = service;
        this.emailService = emailService;
    }

    // 1. CONSUMO DE API EXTERNA RENIEC POR DNI (RestClient nativo en Spring Boot 4)
    @GetMapping("/reniec/{dni}")
    public ResponseEntity<?> consultarDni(@PathVariable String dni) {
        try {
            RestClient restClient = RestClient.create();

            String respuestaJson = restClient.post()
                    .uri(API_URL)
                    .header("Authorization", "Bearer " + API_TOKEN)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("dni", dni))
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(respuestaJson);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "mensaje", "No se pudo consultar el DNI: " + e.getMessage()));
        }
    }

    // 2. API RESTFUL CRUD CON ResponseEntity
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuariosApi() {
        return ResponseEntity.ok(service.listarUsuarios());
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> buscarUsuarioApi(@PathVariable Integer id) {
        Usuario u = service.buscarUsuarioPorId(id);
        return (u != null) ? ResponseEntity.ok(u) : ResponseEntity.notFound().build();
    }

   @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> eliminarUsuarioApi(@PathVariable Integer id) {
        Usuario u = service.buscarUsuarioPorId(id);
        if (u == null) {
            return ResponseEntity.notFound().build();
        }
        boolean correoEnviado = service.eliminarUsuario(id, emailService);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Usuario eliminado correctamente",
                "correoDespedidaEnviado", correoEnviado
        ));
    }
}