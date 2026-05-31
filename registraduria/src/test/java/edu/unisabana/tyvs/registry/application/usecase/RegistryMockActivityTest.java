package edu.unisabana.tyvs.registry.application.usecase;

import edu.unisabana.tyvs.registry.application.port.out.RegistryRepositoryPort;
import edu.unisabana.tyvs.registry.domain.model.Gender;
import edu.unisabana.tyvs.registry.domain.model.Person;
import edu.unisabana.tyvs.registry.domain.model.RegisterResult;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Actividades de pruebas con Mockito.
 *
 * Implementa los casos del README:
 *  1. Mock con existsById()=false → verifica que save() se invoca.
 *  2. Mock que simula excepción SQL → verifica manejo de error.
 *  3. verify(repo).save(...) para confirmar interacción esperada.
 */
public class RegistryMockActivityTest {

    private RegistryRepositoryPort repo;
    private Registry registry;

    @Before
    public void setUp() {
        repo = mock(RegistryRepositoryPort.class);
        registry = new Registry(repo);
    }

    // ------------------------------------------------------------------ //
    // Actividad 1: existsById()=false → save() debe invocarse una vez     //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldCallSaveOnceWhenPersonIsNew() throws Exception {
        // Arrange
        when(repo.existsById(10)).thenReturn(false);
        Person p = new Person("Elena", 10, 28, Gender.FEMALE, true);

        // Act
        RegisterResult result = registry.registerVoter(p);

        // Assert resultado
        assertEquals(RegisterResult.VALID, result);

        // Assert interacción: save() debe haberse llamado exactamente una vez
        verify(repo, times(1)).save(10, "Elena", 28, true);
        verify(repo, times(1)).existsById(10);
    }

    @Test
    public void shouldNotCallSaveWhenPersonAlreadyExists() throws Exception {
        // Arrange
        when(repo.existsById(20)).thenReturn(true);
        Person p = new Person("Marco", 20, 33, Gender.MALE, true);

        // Act
        RegisterResult result = registry.registerVoter(p);

        // Assert resultado
        assertEquals(RegisterResult.DUPLICATED, result);

        // Assert interacción: save() NUNCA debe haberse llamado
        verify(repo, never()).save(anyInt(), anyString(), anyInt(), anyBoolean());
    }

    // ------------------------------------------------------------------ //
    // Actividad 2: simular excepción SQL                                   //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldThrowIllegalStateWhenSaveThrowsSQLException() throws Exception {
        // Arrange: el mock lanza excepción al intentar guardar
        when(repo.existsById(30)).thenReturn(false);
        doThrow(new RuntimeException("Error SQL simulado"))
                .when(repo).save(anyInt(), anyString(), anyInt(), anyBoolean());
        Person p = new Person("Laura", 30, 25, Gender.FEMALE, true);

        // Act + Assert: el caso de uso debe propagar como IllegalStateException
        try {
            registry.registerVoter(p);
            fail("Debe lanzar IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Persistencia:"));
        }
    }

    @Test
    public void shouldThrowIllegalStateWhenExistsThrowsException() throws Exception {
        // Arrange: existsById lanza excepción
        when(repo.existsById(40)).thenThrow(new RuntimeException("Conexión rota"));
        Person p = new Person("Luis", 40, 30, Gender.MALE, true);

        // Act + Assert
        try {
            registry.registerVoter(p);
            fail("Debe lanzar IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Persistencia:"));
        }

        // verify: nunca llega a save()
        verify(repo, never()).save(anyInt(), anyString(), anyInt(), anyBoolean());
    }

    // ------------------------------------------------------------------ //
    // Actividad 3: verify() con argumentos exactos                        //
    // ------------------------------------------------------------------ //

    @Test
    public void shouldSaveWithExactArgumentsForValidPerson() throws Exception {
        // Arrange
        when(repo.existsById(50)).thenReturn(false);
        Person p = new Person("Roberto", 50, 45, Gender.MALE, true);

        // Act
        registry.registerVoter(p);

        // Assert: save() llamado con exactamente estos argumentos
        verify(repo).save(50, "Roberto", 45, true);
    }

    @Test
    public void shouldNeverInteractWithRepoForInvalidInputs() {
        // Prueba de valor límite: nulo, ID=0, menor, fallecido
        registry.registerVoter(null);
        registry.registerVoter(new Person("X", 0, 25, Gender.MALE, true));
        registry.registerVoter(new Person("Y", 60, 15, Gender.MALE, true));
        registry.registerVoter(new Person("Z", 70, 30, Gender.MALE, false));

        // Assert: ninguna de estas condiciones debe llegar al repositorio
        verifyNoInteractions(repo);
    }
}
