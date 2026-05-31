package edu.unisabana.tyvs.registry.application.usecase;

import edu.unisabana.tyvs.registry.domain.model.Gender;
import edu.unisabana.tyvs.registry.domain.model.Person;
import edu.unisabana.tyvs.registry.domain.model.RegisterResult;
import edu.unisabana.tyvs.registry.infrastructure.persistence.FakeRegistryRepository;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Reto adicional del taller: usar FakeRepository (HashMap) en lugar de H2 o Mockito.
 *
 * Ventajas del Fake:
 *  - No requiere BD ni framework de mocking.
 *  - Permite inspeccionar el estado interno del repositorio.
 *  - Más rápido que H2, más realista que un mock.
 */
public class RegistryFakeRepoTest {

    private FakeRegistryRepository fakeRepo;
    private Registry registry;

    @Before
    public void setUp() {
        fakeRepo = new FakeRegistryRepository();
        registry = new Registry(fakeRepo);
    }

    @Test
    public void shouldRegisterValidPersonInFakeRepo() {
        // Arrange
        Person p = new Person("Ana", 100, 30, Gender.FEMALE, true);

        // Act
        RegisterResult result = registry.registerVoter(p);

        // Assert
        assertEquals(RegisterResult.VALID, result);
        assertTrue(fakeRepo.existsById(100));
        assertEquals(1, fakeRepo.size());
    }

    @Test
    public void shouldRejectDuplicateInFakeRepo() {
        // Arrange
        Person p1 = new Person("Ana", 100, 30, Gender.FEMALE, true);
        Person p2 = new Person("AnaDos", 100, 35, Gender.FEMALE, true);

        // Act
        registry.registerVoter(p1);
        RegisterResult result = registry.registerVoter(p2);

        // Assert
        assertEquals(RegisterResult.DUPLICATED, result);
        assertEquals(1, fakeRepo.size()); // solo uno guardado
    }

    @Test
    public void shouldNotSaveUnderageInFakeRepo() {
        // Arrange
        Person menor = new Person("Nino", 200, 15, Gender.MALE, true);

        // Act
        RegisterResult result = registry.registerVoter(menor);

        // Assert
        assertEquals(RegisterResult.UNDERAGE, result);
        assertEquals(0, fakeRepo.size());
    }

    @Test
    public void shouldNotSaveDeadPersonInFakeRepo() {
        // Arrange
        Person fallecido = new Person("Ghost", 300, 40, Gender.UNIDENTIFIED, false);

        // Act
        RegisterResult result = registry.registerVoter(fallecido);

        // Assert
        assertEquals(RegisterResult.DEAD, result);
        assertEquals(0, fakeRepo.size());
    }

    @Test
    public void shouldRegisterMultipleValidPersonsWithDifferentIds() {
        // Arrange
        Person p1 = new Person("Juan", 400, 25, Gender.MALE, true);
        Person p2 = new Person("Maria", 401, 35, Gender.FEMALE, true);

        // Act
        registry.registerVoter(p1);
        registry.registerVoter(p2);

        // Assert
        assertEquals(2, fakeRepo.size());
        assertTrue(fakeRepo.existsById(400));
        assertTrue(fakeRepo.existsById(401));
    }
}
