package in.aushadhisetu.storage;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Shared CRUD implementation. Each concrete repository selects one CSV file. */
public abstract class AbstractCsvRepository<T> implements CsvCrudRepository<T> {
    private final CsvFileStorage storage;
    private final Class<T> type;
    private final String fileName;
    private final Field idField;

    protected AbstractCsvRepository(CsvFileStorage storage, Class<T> type, String fileName) {
        this.storage = storage; this.type = type; this.fileName = fileName;
        try { this.idField = type.getDeclaredField("id"); this.idField.setAccessible(true); }
        catch (NoSuchFieldException ex) { throw new IllegalArgumentException(type.getName() + " must have an id field", ex); }
    }

    @Override public T save(T entity) {
        synchronized (CsvFileStorage.FILE_LOCK) {
            try {
                String id = (String) idField.get(entity);
                if (id == null || id.isBlank()) { id = UUID.randomUUID().toString(); idField.set(entity, id); }
                List<T> rows = storage.readAll(fileName, type);
                boolean replaced = false;
                for (int i = 0; i < rows.size(); i++) {
                    if (id.equals(idOf(rows.get(i)))) { rows.set(i, entity); replaced = true; break; }
                }
                if (!replaced) rows.add(entity);
                storage.writeAll(fileName, type, rows);
                return entity;
            } catch (IllegalAccessException ex) { throw new IllegalStateException("Could not read entity identifier", ex); }
        }
    }

    @Override public List<T> saveAll(Iterable<T> entities) {
        synchronized (CsvFileStorage.FILE_LOCK) {
            List<T> rows = storage.readAll(fileName, type);
            List<T> saved = new ArrayList<>();
            for (T entity : entities) {
                try {
                    String id = (String) idField.get(entity);
                    if (id == null || id.isBlank()) { id = UUID.randomUUID().toString(); idField.set(entity, id); }
                    boolean replaced = false;
                    for (int i = 0; i < rows.size(); i++) {
                        if (id.equals(idOf(rows.get(i)))) { rows.set(i, entity); replaced = true; break; }
                    }
                    if (!replaced) rows.add(entity);
                    saved.add(entity);
                } catch (IllegalAccessException ex) { throw new IllegalStateException("Could not read entity identifier", ex); }
            }
            storage.writeAll(fileName, type, rows);
            return saved;
        }
    }

    @Override public List<T> findAll() { synchronized (CsvFileStorage.FILE_LOCK) { return storage.readAll(fileName, type); } }
    @Override public List<T> findAllById(Iterable<String> ids) {
        Set<String> wanted = new HashSet<>(); ids.forEach(wanted::add);
        return findAll().stream().filter(row -> wanted.contains(idOf(row))).toList();
    }
    @Override public Optional<T> findById(String id) { return findAll().stream().filter(row -> id.equals(idOf(row))).findFirst(); }
    @Override public long count() { return findAll().size(); }
    @Override public boolean existsById(String id) { return findById(id).isPresent(); }

    protected String idOf(T entity) {
        try { return (String) idField.get(entity); }
        catch (IllegalAccessException ex) { throw new IllegalStateException("Could not read entity identifier", ex); }
    }
}
