package com.mamaniazurduyjosefelipe.examen_final_ufv.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@SuppressWarnings({"rawtypes", "unchecked"})
public class VsiafModulosController {

    private final List activos = new ArrayList();
    private final List grupos = new ArrayList();
    private final List oficinas = new ArrayList();
    private final List usuarios = new ArrayList();
    private final List respaldos = new ArrayList();
    private final List unidades = new ArrayList();

    // 1. ACTIVOS FIJOS
    @Operation(
            summary = "Buscar o filtrar activos fijos",
            description = "Filtra activos por grupo contable, auxiliar, oficina, responsable, código, costo inicial o estado de registro.",
            tags = {"1. Activos Fijos"}
    )
    @GetMapping("/activos/buscar")
    public List buscarActivos(
            @RequestParam(required = false) String grupoCodigo,
            @RequestParam(required = false) String auxiliarCodigo,
            @RequestParam(required = false) String oficinaCodigo,
            @RequestParam(required = false) String responsableCodigo,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) Double costo,
            @RequestParam(required = false) String estadoRegistro
    ) {
        List resultado = new ArrayList();
        for (Object obj : activos) {
            Map<String, Object> a = (Map<String, Object>) obj;

            if (grupoCodigo != null && !grupoCodigo.isBlank()
                    && !grupoCodigo.equalsIgnoreCase(String.valueOf(a.get("grupoCodigo")))) {
                continue;
            }
            if (auxiliarCodigo != null && !auxiliarCodigo.isBlank()
                    && !auxiliarCodigo.equalsIgnoreCase(String.valueOf(a.get("auxiliarCodigo")))) {
                continue;
            }
            if (oficinaCodigo != null && !oficinaCodigo.isBlank()
                    && !oficinaCodigo.equalsIgnoreCase(String.valueOf(a.get("oficinaCodigo")))) {
                continue;
            }
            if (responsableCodigo != null && !responsableCodigo.isBlank()
                    && !responsableCodigo.equalsIgnoreCase(String.valueOf(a.get("responsableCodigo")))) {
                continue;
            }
            if (codigo != null && !codigo.isBlank()) {
                String codActual = String.valueOf(a.getOrDefault("codigo", "")).toLowerCase();
                if (!codActual.contains(codigo.toLowerCase())) {
                    continue;
                }
            }
            if (costo != null) {
                try {
                    double costoActual = Double.parseDouble(String.valueOf(a.get("costoInicial")));
                    if (Double.compare(costoActual, costo) != 0) {
                        continue;
                    }
                } catch (Exception e) {
                    continue;
                }
            }
            if (estadoRegistro != null && !estadoRegistro.isBlank()) {
                String estActual = String.valueOf(a.getOrDefault("estadoRegistro", "ELABORADO"));
                if (!estadoRegistro.equalsIgnoreCase(estActual)) {
                    continue;
                }
            }

            resultado.add(a);
        }
        return resultado;
    }

    @Operation(summary = "Listar todos los activos fijos", tags = {"1. Activos Fijos"})
    @GetMapping("/activos")
    public List listarActivos() {
        return activos;
    }

    @Operation(summary = "Registrar nuevo activo fijo (Estado ELABORADO)", tags = {"1. Activos Fijos"})
    @PostMapping("/activos")
    public Map crearActivo(@RequestBody Map activo) {
        activo.putIfAbsent("estadoRegistro", "ELABORADO");
        activos.add(activo);
        return activo;
    }

    @Operation(summary = "Modificar activo fijo por código", tags = {"1. Activos Fijos"})
    @PutMapping("/activos/{codigo}")
    public ResponseEntity<?> actualizarActivo(@PathVariable String codigo, @RequestBody Map<String, Object> datos) {
        for (int i = 0; i < activos.size(); i++) {
            Map<String, Object> a = (Map<String, Object>) activos.get(i);
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                String estado = String.valueOf(a.getOrDefault("estadoRegistro", "ELABORADO"));
                if ("BAJA".equalsIgnoreCase(estado)) {
                    return ResponseEntity.badRequest().body(Map.of("error", "No se puede modificar un activo dado de BAJA."));
                }
                if ("APROBADO".equalsIgnoreCase(estado)) {
                    // En APROBADO solo se actualizan campos literales
                    a.put("descripcion", datos.get("descripcion"));
                    a.put("estadoActivo", datos.get("estadoActivo"));
                    a.put("observaciones", datos.get("observaciones"));
                    a.put("codigoAdi", datos.get("codigoAdi"));
                    a.put("idBien", datos.get("idBien"));
                    a.put("nroConvenio", datos.get("nroConvenio"));
                } else {
                    datos.put("codigo", a.get("codigo"));
                    activos.set(i, datos);
                }
                return ResponseEntity.ok(activos.get(i));
            }
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Aprobar activo fijo (pasa de ELABORADO a APROBADO)", tags = {"1. Activos Fijos"})
    @PutMapping("/activos/{codigo}/aprobar")
    public ResponseEntity<?> aprobarActivo(@PathVariable String codigo) {
        for (Object obj : activos) {
            Map<String, Object> a = (Map<String, Object>) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                if ("BAJA".equalsIgnoreCase(String.valueOf(a.get("estadoRegistro")))) {
                    return ResponseEntity.badRequest().body(Map.of("error", "No se puede aprobar un activo en BAJA."));
                }
                a.put("estadoRegistro", "APROBADO");
                return ResponseEntity.ok(a);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Transferir activo fijo a otra oficina y responsable", tags = {"1. Activos Fijos"})
    @PutMapping("/activos/{codigo}/transferir")
    public ResponseEntity<?> transferirActivo(@PathVariable String codigo, @RequestBody Map<String, Object> destino) {
        for (Object obj : activos) {
            Map<String, Object> a = (Map<String, Object>) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                if ("BAJA".equalsIgnoreCase(String.valueOf(a.get("estadoRegistro")))) {
                    return ResponseEntity.badRequest().body(Map.of("error", "No se puede transferir un activo en BAJA."));
                }
                a.put("oficinaCodigo", destino.get("nuevaOficinaCodigo"));
                a.put("responsableCodigo", destino.get("nuevoResponsableCodigo"));
                return ResponseEntity.ok(a);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar activo fijo (solo si está en ELABORADO)", tags = {"1. Activos Fijos"})
    @DeleteMapping("/activos/{codigo}")
    public ResponseEntity<?> eliminarActivo(@PathVariable String codigo) {
        for (int i = 0; i < activos.size(); i++) {
            Map<String, Object> a = (Map<String, Object>) activos.get(i);
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                String estado = String.valueOf(a.getOrDefault("estadoRegistro", "ELABORADO"));
                if (!"ELABORADO".equalsIgnoreCase(estado)) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Solo se pueden eliminar activos en estado ELABORADO."));
                }
                activos.remove(i);
                return ResponseEntity.ok(Map.of("mensaje", "Activo eliminado correctamente."));
            }
        }
        return ResponseEntity.notFound().build();
    }

    // 2. GRUPOS Y AUXILIARES
    @Operation(summary = "Listar grupos contables y auxiliares (D.S. 24051)", tags = {"2. Grupos y Auxiliares"})
    @GetMapping("/grupos")
    public List listarGrupos() {
        return grupos;
    }

    @Operation(summary = "Registrar nuevo auxiliar en grupo contable", tags = {"2. Grupos y Auxiliares"})
    @PostMapping("/grupos")
    public Map crearGrupo(@RequestBody Map grupo) {
        grupos.add(grupo);
        return grupo;
    }

    // 3. OFICINAS Y RESPONSABLES
    @Operation(summary = "Listar oficinas y responsables", tags = {"3. Oficinas y Responsables"})
    @GetMapping("/oficinas")
    public List listarOficinas() {
        return oficinas;
    }

    @Operation(summary = "Registrar oficina o responsable", tags = {"3. Oficinas y Responsables"})
    @PostMapping("/oficinas")
    public Map crearOficina(@RequestBody Map oficina) {
        oficina.putIfAbsent("estado", "ACTIVO");
        oficinas.add(oficina);
        return oficina;
    }

    // 4. GENERAR REPORTES
    @Operation(summary = "Generar reporte oficial vSIAF (Rep.1 al Rep.17)", tags = {"4. Generar Reportes"})
    @GetMapping("/reportes/{numeroReporte}")
    public Map generarReporte(@PathVariable String numeroReporte) {
        return Map.of(
                "reporte", numeroReporte,
                "entidad", "143 - Universidad Autónoma Tomás Frías",
                "estado", "Generado correctamente"
        );
    }

    // 5. ADMINISTRADORES
    @Operation(summary = "Listar usuarios del sistema (Seguridad)", tags = {"5. Administradores"})
    @GetMapping("/administradores/usuarios")
    public List listarUsuarios() {
        return usuarios;
    }

    @Operation(summary = "Crear usuario Operador o Administrador", tags = {"5. Administradores"})
    @PostMapping("/administradores/usuarios")
    public Map crearUsuario(@RequestBody Map usuario) {
        usuarios.add(usuario);
        return usuario;
    }

    @Operation(summary = "Ejecutar Cierre de Gestión", tags = {"5. Administradores"})
    @PostMapping("/administradores/cierre-gestion")
    public Map cerrarGestion(@RequestParam int gestion) {
        return Map.of("mensaje", "Cierre de gestión " + gestion + " completado.");
    }

    // 6. RESPALDOS BD
    @Operation(summary = "Listar respaldos (.ZIP / .GTZ)", tags = {"6. Respaldos BD"})
    @GetMapping("/respaldos")
    public List listarRespaldos() {
        return respaldos;
    }

    @Operation(summary = "Generar nuevo backup de base de datos", tags = {"6. Respaldos BD"})
    @PostMapping("/respaldos")
    public Map crearRespaldo(@RequestBody Map respaldo) {
        respaldos.add(respaldo);
        return respaldo;
    }

    // 7. ADMINISTRAR UNIDAD
    @Operation(summary = "Listar Unidades Administrativas", tags = {"7. Administrar Unidad"})
    @GetMapping("/unidades")
    public ResponseEntity<List> listarUnidades() {
        return ResponseEntity.ok(unidades);
    }

    @Operation(summary = "Registrar Unidad Administrativa", tags = {"7. Administrar Unidad"})
    @PostMapping("/unidades")
    public ResponseEntity<?> crearUnidad(@RequestBody Map<String, Object> unidad) {
        String codigo = String.valueOf(unidad.getOrDefault("codigo", "")).trim().toUpperCase();
        String descripcion = String.valueOf(unidad.getOrDefault("descripcion", "")).trim().toUpperCase();

        if (codigo.isEmpty() || descripcion.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El código y la descripción de la unidad son obligatorios."));
        }

        // Validar duplicado por código o descripción
        boolean existe = unidades.stream().anyMatch(u -> {
            Map<?, ?> item = (Map<?, ?>) u;
            String codExistente = String.valueOf(item.get("codigo")).trim().toUpperCase();
            String descExistente = String.valueOf(item.get("descripcion")).trim().toUpperCase();
            return codExistente.equals(codigo) || descExistente.equals(descripcion);
        });

        if (existe) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ya existe la unidad con ese código o descripción."));
        }

        unidad.put("codigo", codigo);
        unidad.put("descripcion", descripcion);
        unidades.add(unidad);
        return ResponseEntity.status(HttpStatus.CREATED).body(unidad);
    }

    @Operation(summary = "Actualizar Unidad Administrativa", tags = {"7. Administrar Unidad"})
    @PutMapping("/unidades/{codigoActual}")
    public ResponseEntity<?> actualizarUnidad(
            @PathVariable String codigoActual,
            @RequestBody Map<String, Object> datos) {

        String codBuscar = codigoActual.trim().toUpperCase();
        String nuevoCodigo = String.valueOf(datos.getOrDefault("codigo", codBuscar)).trim().toUpperCase();
        String nuevaDesc = String.valueOf(datos.getOrDefault("descripcion", "")).trim().toUpperCase();

        if (nuevoCodigo.isEmpty() || nuevaDesc.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El código y la descripción de la unidad son obligatorios."));
        }

        // 1. Buscar la unidad que se quiere editar
        Map<String, Object> unidadEncontrada = null;
        for (Object obj : unidades) {
            Map<String, Object> item = (Map<String, Object>) obj;
            if (String.valueOf(item.get("codigo")).trim().toUpperCase().equals(codBuscar)) {
                unidadEncontrada = item;
                break;
            }
        }

        if (unidadEncontrada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontró la unidad con código: " + codBuscar));
        }

        // 2. Validar que el nuevo código o descripción no pertenezca a OTRA unidad
        final Map<String, Object> actual = unidadEncontrada;
        boolean duplicado = unidades.stream().anyMatch(u -> {
            if (u == actual) return false; // ignora la misma unidad que se está editando
            Map<?, ?> item = (Map<?, ?>) u;
            String codExistente = String.valueOf(item.get("codigo")).trim().toUpperCase();
            String descExistente = String.valueOf(item.get("descripcion")).trim().toUpperCase();
            return codExistente.equals(nuevoCodigo) || descExistente.equals(nuevaDesc);
        });

        if (duplicado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ya existe la unidad con ese código o descripción."));
        }

        // 3. Actualizar campos
        unidadEncontrada.putAll(datos);
        unidadEncontrada.put("codigo", nuevoCodigo);
        unidadEncontrada.put("descripcion", nuevaDesc);

        return ResponseEntity.ok(unidadEncontrada);
    }

    @Operation(summary = "Eliminar Unidad Administrativa", tags = {"7. Administrar Unidad"})
    @DeleteMapping("/unidades/{codigo}")
    public ResponseEntity<?> eliminarUnidad(@PathVariable String codigo) {
        String codBuscar = codigo.trim().toUpperCase();
        boolean eliminado = unidades.removeIf(u -> {
            Map<?, ?> item = (Map<?, ?>) u;
            return String.valueOf(item.get("codigo")).trim().toUpperCase().equals(codBuscar);
        });

        if (!eliminado) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontró la unidad con código: " + codBuscar));
        }

        return ResponseEntity.ok(Map.of("mensaje", "Unidad " + codBuscar + " eliminada correctamente."));
    }

    // 8. LOCALIZACIÓN BD
    @Operation(summary = "Consultar estado y directorio de la Base de Datos", tags = {"8. Localización BD"})
    @GetMapping("/localizacion-bd")
    public Map obtenerLocalizacion() {
        return Map.of(
                "directorio", "C:\\vsiaf\\DBFS_RED\\",
                "modoRed", true,
                "motor", "PostgreSQL (Render)"
        );
    }
}