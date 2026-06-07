package com.catsweeper.repository;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory key-value store. For a university project this is enough
 * — swappable for JPA/Mongo later because callers go through {@code SaveManager}.
 */
@Repository
public class InMemoryStore {

    private final Map<String, Map<String, Map<String, Object>>> data
            = new ConcurrentHashMap<>();

    public void put(String namespace, String id, Map<String, Object> snap) {
        data.computeIfAbsent(namespace, k -> new ConcurrentHashMap<>()).put(id, snap);
    }

    public Map<String, Object> get(String namespace, String id) {
        Map<String, Map<String, Object>> ns = data.get(namespace);
        return ns == null ? null : ns.get(id);
    }

    public void remove(String namespace, String id) {
        Map<String, Map<String, Object>> ns = data.get(namespace);
        if (ns != null) ns.remove(id);
    }

    public Map<String, Map<String, Object>> namespace(String ns) {
        return data.getOrDefault(ns, new ConcurrentHashMap<>());
    }
}
