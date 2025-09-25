import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileCabinet implements Cabinet {
    private List<Folder> folders;

    public FileCabinet(List<Folder> folders) {
        this.folders = folders == null ? List.of() : List.copyOf(folders);
    }

    @Override
    public Optional<Folder> findFolderByName(String name) {
        if (name == null) return Optional.empty();
        return filterFirstOnCondition(f -> name.equalsIgnoreCase(f.getName()));
    }

    @Override
    public List<Folder> findFoldersBySize(String size) {
        if (size == null) return List.of();
        final String sizeToFind = normalizeSize(size);
        return filterManyOnCondition(f -> sizeToFind.equals(normalizeSize(f.getSize())));
    }

    @Override
    public int count() {
        return (int) findAllFolders().count();
    }

    private Stream<Folder> findAllFolders() {
        if (folders.isEmpty()) return Stream.empty();

        Set<Folder> alreadyVisitedObjects = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<Folder> stack = new ArrayDeque<>(folders);

        List<Folder> all = new ArrayList<>();
        while (!stack.isEmpty()) {
            Folder current = stack.pop();
            if (!alreadyVisitedObjects.add(current)) continue;

            all.add(current);

            if (current instanceof MultiFolder mf && mf.getFolders() != null) {
                for (Folder child : mf.getFolders()) {
                    if (child != null) stack.push(child);
                }
            }
        }
        return all.stream();
    }

    private Optional<Folder> filterFirstOnCondition(Predicate<Folder> p) {
        return findAllFolders().filter(p).findFirst();
    }

    private List<Folder> filterManyOnCondition(Predicate<Folder> p) {
        return findAllFolders().filter(p).collect(Collectors.toList());
    }

    private static String normalizeSize(String size) {
        return size == null ? "" : size.trim().toUpperCase();
    }
}

