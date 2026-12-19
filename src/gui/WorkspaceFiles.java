package gui;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;
import java.util.Properties;

/** File formats used by the desktop application. Call from a worker thread. */
public final class WorkspaceFiles {
    private static final String VERSION = "1";

    private WorkspaceFiles() {
    }

    public static void saveConfiguration(Path path, Properties values) throws IOException {
        Properties saved = new Properties();
        saved.putAll(values);
        saved.setProperty("simulator.format", VERSION);
        writeSafely(path, writer -> saved.store(writer,
            "Virtual Patient Simulator - illustrative configuration"));
    }

    public static Properties loadConfiguration(Path path) throws IOException {
        Properties values = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            values.load(reader);
        }
        if (!VERSION.equals(values.getProperty("simulator.format"))) {
            throw new IOException("Unsupported configuration format. Open a saved simulator .properties file.");
        }
        return values;
    }

    public static void writeCsv(Path path, String[] headers, Object[][] rows) throws IOException {
        writeSafely(path, writer -> {
            writeRow(writer, headers);
            for (Object[] row : rows) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new IOException("Export cancelled.");
                }
                writeRow(writer, row);
            }
        });
    }

    private static void writeRow(BufferedWriter writer, Object[] values) throws IOException {
        for (int index = 0; index < values.length; index++) {
            if (index > 0) {
                writer.write(',');
            }
            String value = values[index] == null ? "" : values[index].toString();
            writer.write('"');
            writer.write(value.replace("\"", "\"\""));
            writer.write('"');
        }
        writer.newLine();
    }

    public static void writeReport(Path path, String report) throws IOException {
        writeSafely(path, writer -> writer.write(report));
    }

    static void writeSafely(Path path, WriteContent content) throws IOException {
        Path target = path.toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), ".simulator-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                content.write(writer);
            }
            if (Thread.currentThread().isInterrupted()) {
                throw new IOException("Save cancelled.");
            }
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    interface WriteContent {
        void write(BufferedWriter writer) throws IOException;
    }
}
