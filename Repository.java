import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class Repository<T extends Identifiable> {
    private final String entityTypeName;
    private final List<T> items;

    public Repository(String entityTypeName, List<T> initialItems) {
        this.entityTypeName = entityTypeName;
        this.items = new ArrayList<>(initialItems);
    }

    public void add(T item) {
        if (item == null) {
            throw new InvalidMenuDataException("item", "null", "Об'єкт для збереження не може бути null");
        }
        items.add(item);
    }

    public boolean removeById(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public List<T> getAll() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public Optional<T> findById(int id) {
        return items.stream()
                .filter(item -> item.getId() == id)
                .findFirst();
    }

    public Optional<T> findFirst(Predicate<T> predicate) {
        return items.stream()
                .filter(predicate)
                .findFirst();
    }

    public T getByIdOrThrow(int id) throws EntityNotFoundException {
        return findById(id).orElseThrow(() -> new EntityNotFoundException(entityTypeName, id));
    }

    public int generateNextId() {
        return items.stream()
                .mapToInt(Identifiable::getId)
                .max()
                .orElse(0) + 1;
    }
}