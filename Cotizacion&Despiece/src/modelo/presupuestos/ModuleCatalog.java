package modelo.presupuestos;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModuleCatalog {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<SavedModules>>() {}.getType();

    private final Map<String, SavedModules> map = new LinkedHashMap<>();
    private final File jsonFile;

    public ModuleCatalog(File jsonFile) throws IOException {
        this.jsonFile = jsonFile;
        if (!jsonFile.exists()) {
            save();
        } else {
            load();
        }
    }
    
    private String generarSiguienteId() {
        int max = 0;
        for (String key : map.keySet()) {
            if (key != null && key.matches("\\d+")) {
                int val = Integer.parseInt(key);
                if (val > max) {
                    max = val;
                }
            }
        }
        return String.valueOf(max + 1);
    }

    private boolean necesitaNormalizarIds() {
        for (String key : map.keySet()) {
            if (key == null || !key.matches("\\d+")) {
                return true;
            }
        }
        return false;
    }

    private void normalizarIdsSecuenciales() throws IOException {
        List<SavedModules> existentes = new ArrayList<>(map.values());
        map.clear();
        int contador = 1;
        for (SavedModules m : existentes) {
            m.id = String.valueOf(contador++);
            map.put(m.id, m);
        }
        save();
    }

    public List<SavedModules> list() {
        return new ArrayList<>(map.values());
    }

    public SavedModules getById(String id) {
        return map.get(id);
    }

    public SavedModules addOrUpdate(SavedModules m) throws IOException {
        validarYRegistrar(m);
        save();
        return m;
    }

    public void saveAll(List<SavedModules> lista) throws IOException {
        if (lista == null) return;
        for (SavedModules m : lista) {
            validarYRegistrar(m);
        }
        save();
    }

    public boolean removeById(String id) throws IOException {
        if (id == null) return false;
        boolean ok = map.remove(id) != null;
        if (ok) save();
        return ok;
    }

    private void validarYRegistrar(SavedModules m) {
        if (m == null) throw new IllegalArgumentException("Módulo null");
        if (m.nombre == null || m.nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre del módulo requerido");
        }
        if (m.id == null || m.id.trim().isEmpty()) {
            m.id = generarSiguienteId();
        }
        map.put(m.id, m);
    }

    private void load() throws IOException {
        String s = Files.readString(jsonFile.toPath(), StandardCharsets.UTF_8).trim();
        map.clear();
        if (s.isEmpty() || s.equals("[]")) return;

        List<SavedModules> lista = GSON.fromJson(s, LIST_TYPE);
        if (lista != null) {
            for (SavedModules m : lista) {
                if (m == null) continue;
                if (m.id == null || m.id.trim().isEmpty()) {
                    m.id = generarSiguienteId();
                }
                map.put(m.id, m);
            }
        }

        if (necesitaNormalizarIds()) {
            normalizarIdsSecuenciales();
        }
    }

    public void save() throws IOException {
        String json = GSON.toJson(new ArrayList<>(map.values()));
        ArchivoSeguroUtil.escribirSeguroConBackup(jsonFile.toPath(), json);
    }
}