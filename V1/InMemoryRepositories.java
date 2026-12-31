package com.paysmart.adapters;

import com.paysmart.ports.Ports.Repository;
import java.util.*;
import java.util.function.Function;

public class InMemoryRepositories {
    public static class InMemoryRepository<T, ID> implements Repository<T, ID> {
        private final Map<ID, T> store = new LinkedHashMap<>();
        private final Function<T, ID> idExtractor;

        public InMemoryRepository(Function<T, ID> idExtractor) {
            this.idExtractor = idExtractor;
        }

        @Override
        public void save(T item) {
            store.put(idExtractor.apply(item), item);
        }

        @Override
        public Optional<T> findById(ID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<T> findAll() {
            return List.copyOf(store.values()); // defensive copy
        }
    }
}