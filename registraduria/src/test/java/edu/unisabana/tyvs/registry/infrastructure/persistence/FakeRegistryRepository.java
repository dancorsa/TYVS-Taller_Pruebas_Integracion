package edu.unisabana.tyvs.registry.infrastructure.persistence;

import edu.unisabana.tyvs.registry.application.port.out.RegistryRepositoryPort;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación falsa del repositorio usando un HashMap en memoria.
 *
 * Reto adicional del taller: sustituye Mockito por un "fake" que
 * guarda datos realmente, sin necesidad de una BD ni de mocks.
 *
 * Útil cuando:
 *  - Los tests de integración son demasiado lentos con H2.
 *  - Se quiere inspeccionar el estado interno del repositorio en las aserciones.
 *  - Se quiere evitar la complejidad de la configuración de mocks.
 */
public class FakeRegistryRepository implements RegistryRepositoryPort {

    private final Map<Integer, RegistryRecord> store = new HashMap<>();

    @Override
    public void initSchema() {
        // No necesita esquema: usa HashMap
    }

    @Override
    public boolean existsById(int id) {
        return store.containsKey(id);
    }

    @Override
    public void save(int id, String name, int age, boolean isAlive) {
        store.put(id, new RegistryRecord(id, name, age, isAlive));
    }

    @Override
    public Optional<RegistryRecord> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void deleteAll() {
        store.clear();
    }

    public int size() {
        return store.size();
    }
}
