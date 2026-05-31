package edu.unisabana.tyvs.registry.application.usecase;

import edu.unisabana.tyvs.registry.application.port.out.RegistryRepositoryPort;
import edu.unisabana.tyvs.registry.domain.model.Gender;
import edu.unisabana.tyvs.registry.domain.model.Person;
import edu.unisabana.tyvs.registry.domain.model.RegisterResult;
import edu.unisabana.tyvs.registry.infrastructure.persistence.RegistryRepository;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Actividades de pruebas de integración con BD H2.
 *
 * Implementa los casos del README del taller:
 *  - Persona duplicada   → DUPLICATED
 *  - Menor de edad       → UNDERAGE
 *  - Persona fallecida   → DEAD
 *  - ID inválido         → INVALID
 *
 * Formato AAA (Arrange – Act – Assert) en cada prueba.
 */
public class RegistryH2ActivityTest {

    private static final String JDBC = "jdbc:h2:mem:activitydb;DB_CLOSE_DELAY=-1";

    private RegistryRepositoryPort repo;
    private Registry registry;

    @Before
    public void setup() throws Exception {
        // Arrange común: BD limpia antes de cada prueba
        repo = new RegistryRepository(JDBC);
        repo.initSchema();
        repo.deleteAll();
        registry = new Registry(repo);
    }

    // ------------------------------------------------------------------ //
    // Actividad 1: Persona menor de edad → UNDERAGE                       //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldReturnUnderageWhenAgeLessThan18() throws Exception {
        // Arrange
        Person menor = new Person("Sofia", 300, 16, Gender.FEMALE, true);

        // Act
        RegisterResult result = registry.registerVoter(menor);

        // Assert
        assertEquals(RegisterResult.UNDERAGE, result);
        assertFalse("El menor NO debe quedar en BD", repo.existsById(300));
    }

    @Test
    public void shouldReturnUnderageWhenAgeIsExactly17() throws Exception {
        // Arrange
        Person menor = new Person("Lucas", 301, 17, Gender.MALE, true);

        // Act
        RegisterResult result = registry.registerVoter(menor);

        // Assert
        assertEquals(RegisterResult.UNDERAGE, result);
        assertFalse(repo.existsById(301));
    }

    @Test
    public void shouldRegisterWhenAgeIsExactly18() throws Exception {
        // Arrange – límite inferior válido
        Person adulto = new Person("Maria", 302, 18, Gender.FEMALE, true);

        // Act
        RegisterResult result = registry.registerVoter(adulto);

        // Assert
        assertEquals(RegisterResult.VALID, result);
        assertTrue(repo.existsById(302));
    }

    // ------------------------------------------------------------------ //
    // Actividad 2: Persona fallecida → DEAD                               //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldReturnDeadWhenPersonIsNotAlive() throws Exception {
        // Arrange
        Person fallecido = new Person("Carlos", 400, 50, Gender.MALE, false);

        // Act
        RegisterResult result = registry.registerVoter(fallecido);

        // Assert
        assertEquals(RegisterResult.DEAD, result);
        assertFalse("El fallecido NO debe quedar en BD", repo.existsById(400));
    }

    // ------------------------------------------------------------------ //
    // Actividad 3: ID inválido → INVALID                                  //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldReturnInvalidWhenIdIsZero() throws Exception {
        // Arrange
        Person sinId = new Person("Pedro", 0, 25, Gender.MALE, true);

        // Act
        RegisterResult result = registry.registerVoter(sinId);

        // Assert
        assertEquals(RegisterResult.INVALID, result);
    }

    @Test
    public void shouldReturnInvalidWhenIdIsNegative() throws Exception {
        // Arrange
        Person idNegativo = new Person("Juan", -10, 30, Gender.MALE, true);

        // Act
        RegisterResult result = registry.registerVoter(idNegativo);

        // Assert
        assertEquals(RegisterResult.INVALID, result);
    }

    @Test
    public void shouldReturnInvalidWhenPersonIsNull() {
        // Act
        RegisterResult result = registry.registerVoter(null);

        // Assert
        assertEquals(RegisterResult.INVALID, result);
    }

    // ------------------------------------------------------------------ //
    // Actividad 4: Persona duplicada → DUPLICATED                         //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldReturnDuplicatedOnSecondRegistrationWithSameId() throws Exception {
        // Arrange
        Person p1 = new Person("Ana", 500, 30, Gender.FEMALE, true);
        Person p2 = new Person("AnaDos", 500, 35, Gender.FEMALE, true);

        // Act
        RegisterResult primera = registry.registerVoter(p1);
        RegisterResult segunda = registry.registerVoter(p2);

        // Assert
        assertEquals(RegisterResult.VALID, primera);
        assertEquals(RegisterResult.DUPLICATED, segunda);
        assertTrue("El ID 500 debe existir solo una vez", repo.existsById(500));
    }

    // ------------------------------------------------------------------ //
    // Reto adicional: simular fallo de conexión                           //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldThrowExceptionWhenJdbcIsInvalid() {
        // Arrange: URL de conexión rota
        RegistryRepositoryPort repoRoto = new RegistryRepository("jdbc:h2:mem:noexiste;DB_CLOSE_DELAY=0");
        Registry registryRoto = new Registry(repoRoto);
        Person p = new Person("Test", 999, 25, Gender.MALE, true);

        // Act + Assert: se espera IllegalStateException por el fallo de persistencia
        try {
            registryRoto.registerVoter(p);
            fail("Debe lanzar excepción por fallo de conexión");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Persistencia:"));
        }
    }
}
