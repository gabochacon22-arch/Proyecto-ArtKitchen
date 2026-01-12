/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author MSI
 */
public class MaterialCatalog {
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
        Material m = map.get(id);
        if (m == null) throw new IllegalArgumentException("Material no existe: " + id);
        return m;
    }

    public void upsert(Material m) {
        map.put(m.getId(), m);
    }

    // ---- Persistencia JSON sencilla (sin librerías externas) ----
    private void load() throws IOException {
        String s = Files.readString(jsonFile.toPath(), StandardCharsets.UTF_8).trim();
        // Formato esperado (simple):
        // [{"id":"..","nombre":"..","espesorMm":18,"costoPorM2":1234}, ...]
        map.clear();
        if (s.isEmpty() || s.equals("[]")) return;

        // Parser simple (suficiente para este formato)
        // NOTA: si luego usted quiere algo más robusto, le metemos Gson/Jackson.
        String body = s;
        if (body.startsWith("[")) body = body.substring(1);
        if (body.endsWith("]")) body = body.substring(0, body.length()-1);

        String[] objs = splitTopLevelObjects(body);
        for (String obj : objs) {
            Map<String, String> kv = parseObject(obj);
            String id = unquote(kv.get("id"));
            String nombre = unquote(kv.get("nombre"));
            double espesor = Double.parseDouble(kv.get("espesorMm"));
            double costo = Double.parseDouble(kv.get("costoPorM2"));
            map.put(id, new Material(id, nombre, espesor, costo));
        }
    }

    public void save() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        int i = 0;
        for (Material m : map.values()) {
            sb.append("  {");
            sb.append("\"id\":\"").append(escape(m.getId())).append("\",");
            sb.append("\"nombre\":\"").append(escape(m.getNombre())).append("\",");
            sb.append("\"espesorMm\":").append(m.getEspesorMm()).append(",");
            sb.append("\"costoPorM2\":").append(m.getCostoPorM2());
            sb.append("}");
            i++;
            if (i < map.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");
        Files.writeString(jsonFile.toPath(), sb.toString(), StandardCharsets.UTF_8);
    }

    private void seedDefault() {
        upsert(new Material("MELAMINA_18_BLANCO", "Melamina 18mm Blanco", 18, 78000));
        upsert(new Material("MELAMINA_18_NOGAL", "Melamina 18mm Nogal", 18, 88000));
        upsert(new Material("MDF_18", "MDF 18mm", 18, 65000));
        upsert(new Material("MELAMINA_6_FONDO", "Melamina 6mm Fondo", 6, 22000));
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
    private static String unquote(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length()-1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return s;
    }

    private static String[] splitTopLevelObjects(String body) {
        List<String> list = new ArrayList<>();
        int depth = 0;
        int start = -1;
        for (int i=0; i<body.length(); i++) {
            char c = body.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    list.add(body.substring(start, i+1));
                    start = -1;
                }
            }
        }
        return list.toArray(new String[0]);
    }

    private static Map<String,String> parseObject(String obj) {
        // obj: {"id":"X","nombre":"Y","espesorMm":18,"costoPorM2":123}
        Map<String,String> kv = new HashMap<>();
        String s = obj.trim();
        if (s.startsWith("{")) s = s.substring(1);
        if (s.endsWith("}")) s = s.substring(0, s.length()-1);

        // split por comas de primer nivel (sin comillas)
        List<String> parts = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder cur = new StringBuilder();
        for (int i=0; i<s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i==0 || s.charAt(i-1) != '\\')) inQuotes = !inQuotes;
            if (c == ',' && !inQuotes) {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) parts.add(cur.toString());

        for (String p : parts) {
            String[] a = p.split(":", 2);
            if (a.length == 2) kv.put(unquote(a[0].trim()), a[1].trim());
        }
        return kv;
    }
}
