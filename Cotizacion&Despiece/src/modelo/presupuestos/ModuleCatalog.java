package modelo.presupuestos;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ModuleCatalog {

    private final Map<String, SavedModules> map = new LinkedHashMap<>();
    private final File jsonFile;

    public ModuleCatalog(File jsonFile) throws IOException {
        this.jsonFile = jsonFile;
        if (!jsonFile.exists()) {
            save(); // crea []
        } else {
            load();
        }
    }

    public List<SavedModules> list() {
        return new ArrayList<>(map.values());
    }

    public SavedModules getById(String id) {
        return map.get(id);
    }

    public SavedModules addOrUpdate(SavedModules m) throws IOException {
        if (m == null) throw new IllegalArgumentException("Módulo null");
        if (m.nombre == null || m.nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre del módulo requerido");
        }
        if (m.id == null || m.id.trim().isEmpty()) {
            m.id = UUID.randomUUID().toString();
        }
        map.put(m.id, m);
        save();
        return m;
    }

    public boolean removeById(String id) throws IOException {
        if (id == null) return false;
        boolean ok = map.remove(id) != null;
        if (ok) save();
        return ok;
    }

    // ============================ JSON  ============================

    private void load() throws IOException {
        String s = Files.readString(jsonFile.toPath(), StandardCharsets.UTF_8).trim();
        map.clear();
        if (s.isEmpty() || s.equals("[]")) return;

        String body = s;
        if (body.startsWith("[")) body = body.substring(1);
        if (body.endsWith("]")) body = body.substring(0, body.length() - 1);

        List<String> objs = splitTopLevelObjects(body);
        for (String obj : objs) {
            SavedModules m = parseModule(obj);
            map.put(m.id, m);
        }
    }

    public void save() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        int i = 0;

        for (SavedModules m : map.values()) {
            sb.append("  {");
            sb.append("\"id\":\"").append(esc(m.id)).append("\",");
            sb.append("\"nombre\":\"").append(esc(m.nombre)).append("\",");

            sb.append("\"anchoMm\":").append(m.anchoMm).append(",");
            sb.append("\"altoMm\":").append(m.altoMm).append(",");
            sb.append("\"fondoMm\":").append(m.fondoMm).append(",");

            sb.append("\"lateralIzq\":").append(m.lateralIzq).append(",");
            sb.append("\"lateralDer\":").append(m.lateralDer).append(",");
            sb.append("\"piso\":").append(m.piso).append(",");
            sb.append("\"techo\":").append(m.techo).append(",");
            sb.append("\"fondo\":").append(m.fondo).append(",");

            sb.append("\"estantesActivos\":").append(m.estantesActivos).append(",");
            sb.append("\"numEstantes\":").append(m.numEstantes).append(",");

            sb.append("\"materialEstructuraId\":\"").append(esc(m.materialEstructuraId)).append("\",");
            sb.append("\"materialFondoId\":\"").append(esc(m.materialFondoId)).append("\",");

            sb.append("\"desperdicioPct\":").append(m.desperdicioPct).append(",");
            sb.append("\"incluyeCanto\":").append(m.incluyeCanto).append(",");
            sb.append("\"costoCantoPorMl\":").append(m.costoCantoPorMl).append(",");
            sb.append("\"manoObraPct\":").append(m.manoObraPct).append(",");
            sb.append("\"costoMaterialesEmpresaConIva\":").append(m.costoMateriales);




            sb.append("}");
            i++;
            if (i < map.size()) sb.append(",");
            sb.append("\n");
        }

        sb.append("]\n");
        Files.writeString(jsonFile.toPath(), sb.toString(), StandardCharsets.UTF_8);
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static List<String> splitTopLevelObjects(String body) {
        List<String> list = new ArrayList<>();
        int depth = 0;
        int start = -1;
        boolean inQuotes = false;

        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '"' && (i == 0 || body.charAt(i - 1) != '\\')) inQuotes = !inQuotes;

            if (!inQuotes) {
                if (c == '{') {
                    if (depth == 0) start = i;
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0 && start >= 0) {
                        list.add(body.substring(start, i + 1));
                        start = -1;
                    }
                }
            }
        }
        return list;
    }

    private static SavedModules parseModule(String obj) {
        // parser simple (clave:valor), soporta strings, números y booleanos.
        Map<String, String> kv = parseObject(obj);

        SavedModules m = new SavedModules();
        m.id = unq(kv.get("id"));
        m.nombre = unq(kv.get("nombre"));

        m.anchoMm = i(kv.get("anchoMm"));
        m.altoMm  = i(kv.get("altoMm"));
        m.fondoMm = i(kv.get("fondoMm"));

        m.lateralIzq = b(kv.get("lateralIzq"));
        m.lateralDer = b(kv.get("lateralDer"));
        m.piso = b(kv.get("piso"));
        m.techo = b(kv.get("techo"));
        m.fondo = b(kv.get("fondo"));

        m.estantesActivos = b(kv.get("estantesActivos"));
        m.numEstantes = i(kv.get("numEstantes"));

        m.materialEstructuraId = unq(kv.get("materialEstructuraId"));
        m.materialFondoId = unq(kv.get("materialFondoId"));

        m.desperdicioPct = d(kv.get("desperdicioPct"));
        m.incluyeCanto = b(kv.get("incluyeCanto"));
        m.costoCantoPorMl = d(kv.get("costoCantoPorMl"));
        m.manoObraPct = d(kv.get("manoObraPct"));
        
        m.costoMateriales = d(kv.get("costoMaterialesEmpresaConIva"));


        if (m.id == null || m.id.trim().isEmpty()) {
            m.id = java.util.UUID.randomUUID().toString();
        }
        return m;
    }

    private static Map<String, String> parseObject(String obj) {
        Map<String, String> kv = new java.util.HashMap<>();
        String s = obj.trim();
        if (s.startsWith("{")) s = s.substring(1);
        if (s.endsWith("}")) s = s.substring(0, s.length() - 1);

        boolean inQuotes = false;
        StringBuilder cur = new StringBuilder();
        List<String> parts = new ArrayList<>();

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) inQuotes = !inQuotes;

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
            if (a.length == 2) {
                kv.put(unq(a[0].trim()), a[1].trim());
            }
        }
        return kv;
    }

    private static String unq(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1)
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");
        }
        return s;
    }

    private static int i(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private static double d(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; }
    }

    private static boolean b(String s) {
        return "true".equalsIgnoreCase(s);
    }
}

