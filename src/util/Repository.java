package util;

import java.util.ArrayList;
import java.util.List;

// Generic class using type parameter T and diamond operator support
public class Repository<T> {
    private final List<T> items = new ArrayList<>();

    public void add(T item) {
        items.add(item);
    }

    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    public void clear() {
        items.clear();
    }

    // Wildcard method demonstrating upper-bounded/unbounded wildcard awareness
    public static void printAllItems(List<?> list) {
        list.forEach(System.out::println);
    }
}