package com.gimnasio.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.model.Usuario;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.mongodb.uri=mongodb://localhost:27017/gimnasio_auth_flow_test",
        "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "app.jwt.expiration-ms=3600000"
})
class AuthFlowIntegrationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void publicRegistrationCreatesMemberSessionAndProtectsInternalData() throws Exception {
        String unique = UUID.randomUUID().toString();
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest registrationRequest = HttpRequest.newBuilder(uri("/api/auth/registro"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(
                        Map.of(
                                "nombre", "Socio",
                                "apellido", "Prueba",
                                "documento", unique,
                                "correo", unique + "@example.test",
                                "telefono", "3000000000",
                                "password", "secure-pass-123"))))
                .build();
        HttpResponse<String> registration = client.send(
                registrationRequest,
                HttpResponse.BodyHandlers.ofString());

        assertEquals(201, registration.statusCode());
        JsonNode response = objectMapper.readTree(registration.body());
        String token = response.path("token").asText();
        assertNotNull(token);
        assertEquals("SOCIO", response.path("usuario").path("rol").asText());
        assertFalse(response.path("usuario").has("passwordHash"));

        HttpResponse<String> ownProfile = client.send(
                HttpRequest.newBuilder(uri("/api/mi-cuenta"))
                        .header("Authorization", "Bearer " + token)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, ownProfile.statusCode());
        assertEquals(
                unique + "@example.test",
                objectMapper.readTree(ownProfile.body()).path("correo").asText());

        HttpResponse<String> emptyRoutine = client.send(
                HttpRequest.newBuilder(uri("/api/mi-cuenta/rutina"))
                        .header("Authorization", "Bearer " + token)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(204, emptyRoutine.statusCode());

        String routineBody = objectMapper.writeValueAsString(Map.of(
                "ejercicios",
                List.of(Map.of(
                        "dia", "Lunes",
                        "nombre", "Sentadilla",
                        "series", 4,
                        "repeticiones", 10,
                        "notas", "Peso moderado"))));
        HttpResponse<String> savedRoutine = client.send(
                HttpRequest.newBuilder(uri("/api/mi-cuenta/rutina"))
                        .header("Authorization", "Bearer " + token)
                        .header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(routineBody))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, savedRoutine.statusCode(), savedRoutine.body());
        assertEquals(
                "Sentadilla",
                objectMapper.readTree(savedRoutine.body())
                        .path("ejercicios").get(0).path("nombre").asText());

        String invalidRoutineBody = objectMapper.writeValueAsString(Map.of(
                "ejercicios",
                List.of(Map.of(
                        "dia", "Funday",
                        "nombre", "",
                        "series", 0,
                        "repeticiones", 101,
                        "notas", ""))));
        HttpResponse<String> invalidRoutine = client.send(
                HttpRequest.newBuilder(uri("/api/mi-cuenta/rutina"))
                        .header("Authorization", "Bearer " + token)
                        .header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(invalidRoutineBody))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(400, invalidRoutine.statusCode(), invalidRoutine.body());

        String otherUnique = UUID.randomUUID().toString();
        HttpResponse<String> otherRegistration = client.send(
                HttpRequest.newBuilder(uri("/api/auth/registro"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(
                                Map.of(
                                        "nombre", "Otro",
                                        "apellido", "Socio",
                                        "documento", otherUnique,
                                        "correo", otherUnique + "@example.test",
                                        "telefono", "3000000001",
                                        "password", "secure-pass-123"))))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, otherRegistration.statusCode());
        String otherToken = objectMapper.readTree(otherRegistration.body()).path("token").asText();
        HttpResponse<String> otherRoutine = client.send(
                HttpRequest.newBuilder(uri("/api/mi-cuenta/rutina"))
                        .header("Authorization", "Bearer " + otherToken)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(204, otherRoutine.statusCode());

        HttpResponse<String> deniedAdminData = client.send(
                HttpRequest.newBuilder(uri("/api/usuarios"))
                        .header("Authorization", "Bearer " + token)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(403, deniedAdminData.statusCode(), deniedAdminData.body());

        HttpResponse<String> anonymousSocios = client.send(
                HttpRequest.newBuilder(uri("/api/socios"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, anonymousSocios.statusCode());
    }

    @Test
    void administratorCanEnableAccessForAnExistingMemberProfile() throws Exception {
        String unique = UUID.randomUUID().toString();
        Socio socio = new Socio(
                "Socio", "Existente", unique, unique + "@example.test", "3000000000");
        Socio savedSocio = socioRepository.save(socio);

        Usuario administrador = new Usuario();
        administrador.setNombre("Administrador de prueba");
        administrador.setCorreo(unique + "-admin@example.test");
        administrador.setPasswordHash(passwordEncoder.encode("admin-pass-123"));
        administrador.setRol(RolUsuario.ADMINISTRADOR);
        usuarioRepository.save(administrador);

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> login = client.send(
                HttpRequest.newBuilder(uri("/api/auth/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(
                                Map.of(
                                        "correo", administrador.getCorreo(),
                                        "password", "admin-pass-123"))))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, login.statusCode());
        String adminToken = objectMapper.readTree(login.body()).path("token").asText();

        String requestBody = objectMapper.writeValueAsString(Map.of(
                "socioId", savedSocio.getId(),
                "password", "member-pass-123"));
        HttpResponse<String> anonymousRequest = client.send(
                HttpRequest.newBuilder(uri("/api/usuarios/socios"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, anonymousRequest.statusCode());

        HttpResponse<String> habilitar = client.send(
                HttpRequest.newBuilder(uri("/api/usuarios/socios"))
                        .header("Authorization", "Bearer " + adminToken)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, habilitar.statusCode(), habilitar.body());
        JsonNode user = objectMapper.readTree(habilitar.body());
        assertEquals("SOCIO", user.path("rol").asText());
        assertEquals(savedSocio.getId(), user.path("socioId").asText());
        assertFalse(user.has("passwordHash"));

        HttpResponse<String> memberLogin = client.send(
                HttpRequest.newBuilder(uri("/api/auth/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(
                                Map.of(
                                        "correo", socio.getCorreo(),
                                        "password", "member-pass-123"))))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, memberLogin.statusCode());
        String memberToken = objectMapper.readTree(memberLogin.body()).path("token").asText();

        HttpResponse<String> ownProfile = client.send(
                HttpRequest.newBuilder(uri("/api/mi-cuenta"))
                        .header("Authorization", "Bearer " + memberToken)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, ownProfile.statusCode());
        assertEquals(
                socio.getCorreo(),
                objectMapper.readTree(ownProfile.body()).path("correo").asText());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
