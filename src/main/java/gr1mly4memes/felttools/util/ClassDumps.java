package gr1mly4memes.felttools.util;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;
import org.objectweb.asm.ClassReader;

/** Writes class bytes to a directory for use with tools such as javap. */
public final class ClassDumps {
    private static final Pattern INTERNAL_NAME = Pattern.compile("[\\p{L}\\p{N}_$-]+(?:/[\\p{L}\\p{N}_$-]+)*");

    private ClassDumps() {
    }

    public static Path write(Path directory, byte[] bytes) throws IOException {
        String name = new ClassReader(bytes).getClassName();
        if (!INTERNAL_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Cannot dump class with internal name " + name);
        }

        Files.createDirectories(directory);
        Path output = directory.resolve(name.replace('/', '.') + ".class");
        Path temporary = Files.createTempFile(directory, ".felttools-", ".class");
        try {
            Files.write(temporary, bytes);
            try {
                return Files.move(temporary, output, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                return Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
