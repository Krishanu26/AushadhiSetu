package in.aushadhisetu.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reads and writes one CSV file per aggregate. Writes use a temporary file and atomic move
 * where supported, so a process interruption does not leave a half-written CSV behind.
 * A single JVM-wide lock protects read-modify-write operations in this local demo.
 */
@Component
public class CsvFileStorage {
    public static final Object FILE_LOCK = new Object();
    private final Path directory;

    public CsvFileStorage(@Value("${app.storage.csv-directory:./data}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public Path getDirectory() { return directory; }

    public <T> List<T> readAll(String fileName, Class<T> type) {
        synchronized (FILE_LOCK) {
            Path file = safePath(fileName);
            if (!Files.exists(file)) return new ArrayList<>();
            try {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (content.isBlank()) return new ArrayList<>();
                List<List<String>> records = parseCsv(content);
                if (records.isEmpty()) return new ArrayList<>();
                List<Field> fields = csvFields(type);
                Map<String, Field> fieldsByName = new LinkedHashMap<>();
                for (Field field : fields) fieldsByName.put(field.getName(), field);
                List<String> header = records.get(0);
                List<T> result = new ArrayList<>();
                for (int rowIndex = 1; rowIndex < records.size(); rowIndex++) {
                    List<String> row = records.get(rowIndex);
                    if (row.size() == 1 && row.get(0).isEmpty()) continue;
                    var constructor = type.getDeclaredConstructor();
                    constructor.setAccessible(true);
                    T instance = constructor.newInstance();
                    for (int column = 0; column < header.size(); column++) {
                        Field field = fieldsByName.get(header.get(column));
                        if (field == null || column >= row.size()) continue;
                        field.setAccessible(true);
                        field.set(instance, parseValue(row.get(column), field.getType()));
                    }
                    result.add(instance);
                }
                return result;
            } catch (Exception ex) {
                throw new IllegalStateException("Could not read " + file.getFileName() + " from " + directory + ": " + ex.getMessage(), ex);
            }
        }
    }

    public <T> void writeAll(String fileName, Class<T> type, List<T> rows) {
        synchronized (FILE_LOCK) {
            Path file = safePath(fileName);
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            try {
                Files.createDirectories(directory);
                List<Field> fields = csvFields(type);
                StringBuilder csv = new StringBuilder();
                csv.append(fields.stream().map(Field::getName).map(CsvFileStorage::escape).reduce((a, b) -> a + "," + b).orElse(""));
                csv.append("\r\n");
                for (T row : rows) {
                    List<String> values = new ArrayList<>(fields.size());
                    for (Field field : fields) {
                        field.setAccessible(true);
                        Object value = field.get(row);
                        values.add(escape(formatValue(value)));
                    }
                    csv.append(String.join(",", values)).append("\r\n");
                }
                Files.writeString(temporary, csv.toString(), StandardCharsets.UTF_8);
                try {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ignored) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (Exception ex) {
                try { Files.deleteIfExists(temporary); } catch (IOException ignored) { }
                throw new IllegalStateException("Could not write " + file.getFileName() + " to " + directory + ": " + ex.getMessage(), ex);
            }
        }
    }

    private Path safePath(String fileName) {
        if (fileName == null || !fileName.matches("[a-z_]+\\.csv"))
            throw new IllegalArgumentException("Invalid CSV storage filename: " + fileName);
        Path result = directory.resolve(fileName).normalize();
        if (!result.getParent().equals(directory)) throw new IllegalArgumentException("CSV path must remain inside the data directory");
        return result;
    }

    private static List<Field> csvFields(Class<?> type) {
        return Arrays.stream(type.getDeclaredFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()) && !Modifier.isTransient(field.getModifiers()) && !field.isSynthetic())
                .toList();
    }

    private static String formatValue(Object value) {
        if (value == null) return "";
        if (value instanceof Enum<?> enumValue) return enumValue.name();
        return value.toString();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object parseValue(String value, Class<?> type) {
        if (value == null || value.isEmpty()) {
            if (type == boolean.class) return false;
            if (type.isPrimitive()) return 0;
            return null;
        }
        if (type == String.class) return value;
        if (type == Integer.class || type == int.class) return Integer.valueOf(value);
        if (type == Long.class || type == long.class) return Long.valueOf(value);
        if (type == Double.class || type == double.class) return Double.valueOf(value);
        if (type == Boolean.class || type == boolean.class) return Boolean.valueOf(value);
        if (type == BigDecimal.class) return new BigDecimal(value);
        if (type == LocalDate.class) return LocalDate.parse(value);
        if (type == LocalDateTime.class) return LocalDateTime.parse(value);
        if (type.isEnum()) return Enum.valueOf((Class<? extends Enum>) type, value);
        throw new IllegalArgumentException("Unsupported CSV field type: " + type.getName());
    }

    private static String escape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r"))
            return "\"" + value.replace("\"", "\"\"") + "\"";
        return value;
    }

    /** Minimal RFC-4180 parser supporting quoted commas, quotes and multiline fields. */
    private static List<List<String>> parseCsv(String input) {
        List<List<String>> records = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (quoted) {
                if (ch == '"') {
                    if (i + 1 < input.length() && input.charAt(i + 1) == '"') { field.append('"'); i++; }
                    else quoted = false;
                } else field.append(ch);
            } else if (ch == '"' && field.isEmpty()) {
                quoted = true;
            } else if (ch == ',') {
                row.add(field.toString()); field.setLength(0);
            } else if (ch == '\n' || ch == '\r') {
                row.add(field.toString()); field.setLength(0);
                if (!(row.size() == 1 && row.get(0).isEmpty())) records.add(row);
                row = new ArrayList<>();
                if (ch == '\r' && i + 1 < input.length() && input.charAt(i + 1) == '\n') i++;
            } else field.append(ch);
        }
        if (quoted) throw new IllegalArgumentException("CSV contains an unclosed quoted field");
        if (!field.isEmpty() || !row.isEmpty()) { row.add(field.toString()); records.add(row); }
        if (!records.isEmpty() && !records.get(0).isEmpty() && records.get(0).get(0).startsWith("\uFEFF")) {
            List<String> header = new ArrayList<>(records.get(0));
            header.set(0, header.get(0).substring(1)); records.set(0, header);
        }
        return records;
    }
}
