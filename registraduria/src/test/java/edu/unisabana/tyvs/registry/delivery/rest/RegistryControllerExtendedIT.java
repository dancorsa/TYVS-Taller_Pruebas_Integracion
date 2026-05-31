package edu.unisabana.tyvs.registry.delivery.rest;

import edu.unisabana.tyvs.registry.application.port.out.RegistryRepositoryPort;
import edu.unisabana.tyvs.registry.infrastructure.persistence.RegistryRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;

/**
 * Actividades de pruebas de sistema (caja negra) sobre POST /register.
 *
 * Casos del README:
 *  1. JSON válido        → 200 VALID
 *  2. JSON fallecido     → 200 DEAD
 *  3. JSON menor         → 200 UNDERAGE
 *  4. JSON duplicado     → 200 DUPLICATED
 *  5. JSON con gender inválido → 500 (defecto conocido DEF-05)
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RegistryControllerExtendedIT {

    @TestConfiguration
    static class TestBeans {
        @Bean
        public RegistryRepositoryPort registryRepositoryPort() throws Exception {
            String jdbc = "jdbc:h2:mem:extendedittest;DB_CLOSE_DELAY=-1";
            RegistryRepository repo = new RegistryRepository(jdbc);
            repo.initSchema();
            return repo;
        }

        @Bean
        public edu.unisabana.tyvs.registry.application.usecase.Registry registry(RegistryRepositoryPort port) {
            return new edu.unisabana.tyvs.registry.application.usecase.Registry(port);
        }
    }

    @Autowired
    private TestRestTemplate rest;

    private ResponseEntity<String> post(String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.postForEntity("/register", new HttpEntity<>(json, headers), String.class);
    }

    // Actividad 1: Registro exitoso
    @Test
    public void shouldReturnValidForCorrectPerson() {
        String json = "{\"name\":\"Ana\",\"id\":2001,\"age\":30,\"gender\":\"FEMALE\",\"alive\":true}";
        ResponseEntity<String> resp = post(json);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("VALID", resp.getBody());
    }

    // Actividad 1: Persona fallecida
    @Test
    public void shouldReturnDeadForDeceasedPerson() {
        String json = "{\"name\":\"Carlos\",\"id\":2002,\"age\":50,\"gender\":\"MALE\",\"alive\":false}";
        ResponseEntity<String> resp = post(json);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("DEAD", resp.getBody());
    }

    // Actividad 1: Menor de edad
    @Test
    public void shouldReturnUnderageForMinor() {
        String json = "{\"name\":\"Nino\",\"id\":2003,\"age\":15,\"gender\":\"MALE\",\"alive\":true}";
        ResponseEntity<String> resp = post(json);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("UNDERAGE", resp.getBody());
    }

    // Actividad 1: Registro duplicado
    @Test
    public void shouldReturnDuplicatedOnSecondPost() {
        String json1 = "{\"name\":\"Pedro\",\"id\":2004,\"age\":35,\"gender\":\"MALE\",\"alive\":true}";
        String json2 = "{\"name\":\"PedroDos\",\"id\":2004,\"age\":40,\"gender\":\"MALE\",\"alive\":true}";

        ResponseEntity<String> r1 = post(json1);
        ResponseEntity<String> r2 = post(json2);

        assertEquals("VALID", r1.getBody());
        assertEquals("DUPLICATED", r2.getBody());
    }

    /**
     * Actividad 3: prueba negativa con gender inválido.
     *
     * DEFECTO CONOCIDO (DEF-05): el sistema devuelve HTTP 500 en lugar de 400.
     * Estado del defecto: Abierto — falta @ExceptionHandler en el controlador.
     *
     * Este test documenta el comportamiento actual (no el esperado)
     * para evidenciar el defecto.
     */
    @Test
    public void shouldReturn500ForInvalidGender_KnownDefect() {
        String json = "{\"name\":\"Laura\",\"id\":2005,\"age\":20,\"gender\":\"INVALIDO\",\"alive\":true}";
        ResponseEntity<String> resp = post(json);
        // Comportamiento actual (defecto): 500
        // Comportamiento esperado: 400
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }
}
