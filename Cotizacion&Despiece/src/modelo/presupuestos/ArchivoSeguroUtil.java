package modelo.presupuestos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

public final class ArchivoSeguroUtil {

    public static final Path EXCEL_BD_PRECIOS = Path.of("data", "BD_Precios.xlsx");
    private static final Path BACKUP_DIR = Path.of("data", "backups");
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final int MAX_BACKUPS_POR_ARCHIVO = 10;

    private ArchivoSeguroUtil() {}

    public static void escribirSeguroConBackup(Path destino, String contenido) throws IOException {
        Path absDestino = destino.toAbsolutePath();
        if (absDestino.getParent() != null) {
            Files.createDirectories(absDestino.getParent());
        }

        // 1) Respaldo automático si ya existe el archivo
        if (Files.exists(absDestino)) {
            Files.createDirectories(BACKUP_DIR);
            String nombre = absDestino.getFileName().toString();
            String backupNombre = nombre + "_" + LocalDateTime.now().format(TS_FMT) + ".bak";
            Files.copy(absDestino, BACKUP_DIR.resolve(backupNombre), StandardCopyOption.REPLACE_EXISTING);
            limpiarBackupsAntiguos(nombre);
        }

        // 2) Escritura en temporal y reemplazo atómico (con fallback para Windows/OneDrive)
        Path temporal = absDestino.resolveSibling(absDestino.getFileName().toString() + ".tmp");
        Files.writeString(temporal, contenido, StandardCharsets.UTF_8);
        try {
            Files.move(temporal, absDestino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporal, absDestino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static Sheet buscarHojaBdPrecios(Workbook wb) {
        if (wb == null) return null;
        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            String nombre = wb.getSheetName(i).trim().replaceAll("\\s+", " ");
            if (nombre.equalsIgnoreCase("BD Precios")) {
                return wb.getSheetAt(i);
            }
        }
        return null;
    }

    private static void limpiarBackupsAntiguos(String nombreBase) {
        String prefijo = nombreBase + "_";
        try (Stream<Path> stream = Files.list(BACKUP_DIR)) {
            List<Path> backups = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().startsWith(prefijo))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .toList();

            for (int i = MAX_BACKUPS_POR_ARCHIVO; i < backups.size(); i++) {
                Files.deleteIfExists(backups.get(i));
            }
        } catch (IOException ignore) {
            // No interrumpir el guardado si falla la limpieza de backups viejos
        }
    }
}