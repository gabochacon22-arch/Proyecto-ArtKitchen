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

public class MaterialCatalog {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<Material>>() {}.getType();

    private final Map<String, Material> map = new LinkedHashMap<>();
    private final File jsonFile;

    public MaterialCatalog(File jsonFile) throws IOException {
        this.jsonFile = jsonFile;
        if (!jsonFile.exists()) {
            seedDefault();
            save();
        } else {
            load();
        }
    }

    public List<Material> list() {
        return new ArrayList<>(map.values());
    }

    public Material getById(String id) {
        return map.get(id);
    }

    public void upsert(Material m) {
        map.put(m.getId(), m);
    }

    public boolean removeById(String id) {
        if (id == null) return false;
        return map.remove(id) != null;
    }

    private void load() throws IOException {
        String s = Files.readString(jsonFile.toPath(), StandardCharsets.UTF_8).trim();
        map.clear();
        if (s.isEmpty() || s.equals("[]")) return;

        List<Material> lista = GSON.fromJson(s, LIST_TYPE);
        if (lista != null) {
            for (Material m : lista) {
                if (m != null && m.getId() != null && !m.getId().isBlank()) {
                    map.put(m.getId(), m);
                }
            }
        }
    }

    public void save() throws IOException {
        String json = GSON.toJson(new ArrayList<>(map.values()));
        ArchivoSeguroUtil.escribirSeguroConBackup(jsonFile.toPath(), json);
    }

    private void seedDefault() {
        upsert(new Material("MELAMINA_18_BLANCO", "Melamina 18mm Blanco", 18, 78000));
        upsert(new Material("MELAMINA_18_NOGAL", "Melamina 18mm Nogal", 18, 88000));
        upsert(new Material("MDF_18", "MDF 18mm", 18, 65000));
        upsert(new Material("MELAMINA_6_FONDO", "Melamina 6mm Fondo", 6, 22000));
    }
}