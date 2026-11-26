package in.aushadhisetu.storage;

import java.util.List;
import java.util.Optional;

/** Small repository contract backed by local RFC-4180 CSV files. */
public interface CsvCrudRepository<T> {
    T save(T entity);
    List<T> saveAll(Iterable<T> entities);
    List<T> findAll();
    List<T> findAllById(Iterable<String> ids);
    Optional<T> findById(String id);
    long count();
    boolean existsById(String id);
}
