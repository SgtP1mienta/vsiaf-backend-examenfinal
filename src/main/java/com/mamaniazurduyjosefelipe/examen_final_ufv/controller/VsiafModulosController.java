package com.mamaniazurduyjosefelipe.examen_final_ufv.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
    private final List transferencias = new ArrayList();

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
            Map a = (Map) obj;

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

    @Operation(summary = "Listar historial de transferencias de activos", tags = {"1. Activos Fijos"})
    @GetMapping("/activos/transferencias")
    public List listarTransferencias() {
        return transferencias;
    }

    @Operation(summary = "Listar todos los activos fijos", tags = {"1. Activos Fijos"})
    @GetMapping("/activos")
    public List listarActivos() {
        return activos;
    }

    @Operation(summary = "Obtener un activo fijo por código", tags = {"1. Activos Fijos"})
    @GetMapping("/activos/{codigo}")
    public ResponseEntity<?> obtenerActivoPorCodigo(@PathVariable String codigo) {
        for (Object obj : activos) {
            Map a = (Map) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                return ResponseEntity.ok(a);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "No se encontró el activo con código: " + codigo));
    }

    @Operation(summary = "Registrar nuevo activo fijo (Estado ELABORADO)", tags = {"1. Activos Fijos"})
    @PostMapping("/activos")
    public Map crearActivo(@RequestBody Map activo) {
        activo.putIfAbsent("estadoRegistro", "ELABORADO");
        activos.add(activo);
        return activo;
    }

    @Operation(summary = "Duplicar activo fijo con un nuevo código", tags = {"1. Activos Fijos"})
    @PostMapping("/activos/{codigo}/duplicar")
    public ResponseEntity<?> duplicarActivo(@PathVariable String codigo, @RequestBody Map datos) {
        String nuevoCodigo = String.valueOf(datos.getOrDefault("nuevoCodigo", "")).trim();
        if (nuevoCodigo.isEmpty() || nuevoCodigo.length() > 15) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El nuevo código es obligatorio y debe tener máximo 15 caracteres."));
        }

        for (Object obj : activos) {
            Map a = (Map) obj;
            if (nuevoCodigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Ya existe un activo con el código: " + nuevoCodigo));
            }
        }

        for (Object obj : activos) {
            Map original = (Map) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(original.get("codigo")))) {
                Map copia = new HashMap(original);
                copia.put("codigo", nuevoCodigo);
                copia.put("estadoRegistro", "ELABORADO");
                copia.remove("fechaBaja");
                copia.remove("motivoBaja");
                activos.add(copia);
                return ResponseEntity.status(HttpStatus.CREATED).body(copia);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "No se encontró el activo original con código: " + codigo));
    }

    @Operation(summary = "Modificar activo fijo por código", tags = {"1. Activos Fijos"})
    @PutMapping("/activos/{codigo}")
    public ResponseEntity<?> actualizarActivo(@PathVariable String codigo, @RequestBody Map datos) {
        for (int i = 0; i < activos.size(); i++) {
            Map a = (Map) activos.get(i);
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                String estado = String.valueOf(a.getOrDefault("estadoRegistro", "ELABORADO"));
                if ("BAJA".equalsIgnoreCase(estado)) {
                    return ResponseEntity.badRequest().body(Map.of("error", "No se puede modificar un activo dado de BAJA."));
                }
                if ("APROBADO".equalsIgnoreCase(estado)) {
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
            Map a = (Map) obj;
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

    @Operation(summary = "Dar de baja un activo fijo", tags = {"1. Activos Fijos"})
    @PutMapping("/activos/{codigo}/baja")
    public ResponseEntity<?> darDeBajaActivo(@PathVariable String codigo, @RequestBody(required = false) Map datos) {
        for (Object obj : activos) {
            Map a = (Map) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                if ("BAJA".equalsIgnoreCase(String.valueOf(a.get("estadoRegistro")))) {
                    return ResponseEntity.badRequest().body(Map.of("error", "El activo ya se encuentra dado de BAJA."));
                }
                String motivo = (datos != null && datos.get("motivo") != null)
                        ? String.valueOf(datos.get("motivo"))
                        : "Baja registrada desde API";
                String fecha = (datos != null && datos.get("fechaBaja") != null)
                        ? String.valueOf(datos.get("fechaBaja"))
                        : LocalDate.now().toString();

                a.put("estadoRegistro", "BAJA");
                a.put("motivoBaja", motivo);
                a.put("fechaBaja", fecha);
                return ResponseEntity.ok(a);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Transferir activo fijo (oficina, responsable y opcionalmente unidad/auxiliar)", tags = {"1. Activos Fijos"})
    @PutMapping("/activos/{codigo}/transferir")
    public ResponseEntity<?> transferirActivo(@PathVariable String codigo, @RequestBody Map destino) {
        for (Object obj : activos) {
            Map a = (Map) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                if ("BAJA".equalsIgnoreCase(String.valueOf(a.get("estadoRegistro")))) {
                    return ResponseEntity.badRequest().body(Map.of("error", "No se puede transferir un activo en BAJA."));
                }

                Map registroHistorial = new LinkedHashMap();
                registroHistorial.put("fecha", LocalDate.now().toString());
                registroHistorial.put("codigoActivo", a.get("codigo"));
                registroHistorial.put("descripcion", a.get("descripcion"));
                registroHistorial.put("unidadAnterior", a.getOrDefault("unidadCodigo", ""));
                registroHistorial.put("oficinaAnterior", a.get("oficinaCodigo"));
                registroHistorial.put("responsableAnterior", a.get("responsableCodigo"));

                if (destino.get("nuevaUnidad") != null && !String.valueOf(destino.get("nuevaUnidad")).isBlank()) {
                    a.put("unidadCodigo", destino.get("nuevaUnidad"));
                }
                if (destino.get("nuevoAuxiliarCodigo") != null) {
                    a.put("auxiliarCodigo", destino.get("nuevoAuxiliarCodigo"));
                }
                if (destino.get("nuevaOficinaCodigo") != null) {
                    a.put("oficinaCodigo", destino.get("nuevaOficinaCodigo"));
                }
                if (destino.get("nuevoResponsableCodigo") != null) {
                    a.put("responsableCodigo", destino.get("nuevoResponsableCodigo"));
                }

                registroHistorial.put("unidadNueva", a.getOrDefault("unidadCodigo", ""));
                registroHistorial.put("oficinaNueva", a.get("oficinaCodigo"));
                registroHistorial.put("responsableNuevo", a.get("responsableCodigo"));
                transferencias.add(0, registroHistorial);

                return ResponseEntity.ok(a);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Calcular actualización UFV y depreciación de un activo", tags = {"1. Activos Fijos"})
    @GetMapping("/activos/{codigo}/depreciacion")
    public ResponseEntity<?> calcularDepreciacion(
            @PathVariable String codigo,
            @RequestParam double ufvFinal,
            @RequestParam(required = false) String fechaCalculo
    ) {
        for (Object obj : activos) {
            Map a = (Map) obj;
            if (codigo.equalsIgnoreCase(String.valueOf(a.get("codigo")))) {
                double costoInicial = Double.parseDouble(String.valueOf(a.getOrDefault("costoInicial", 0)));
                double ufvInicial = Double.parseDouble(String.valueOf(a.getOrDefault("indiceUfv", ufvFinal)));
                double depAcuInicial = Double.parseDouble(String.valueOf(a.getOrDefault("depAcuInicial", 0)));
                double porcentajeDep = Double.parseDouble(String.valueOf(a.getOrDefault("porcentajeDepreciacion", 0)));

                double factorActual = (ufvInicial > 0) ? (ufvFinal / ufvInicial) : 1.0;
                double valorActual = Math.round(costoInicial * factorActual * 100.0) / 100.0;
                double depGestion = Math.round(valorActual * (porcentajeDep / 100.0) * 100.0) / 100.0;
                double depAcumulada = Math.round((depAcuInicial * factorActual + depGestion) * 100.0) / 100.0;
                double valorNeto = Math.max(0.0, Math.round((valorActual - depAcumulada) * 100.0) / 100.0);

                Map resultado = new LinkedHashMap();
                resultado.put("codigo", a.get("codigo"));
                resultado.put("fechaCalculo", fechaCalculo != null ? fechaCalculo : LocalDate.now().toString());
                resultado.put("ufvInicial", ufvInicial);
                resultado.put("ufvFinal", ufvFinal);
                resultado.put("factorActual", Math.round(factorActual * 1000000.0) / 1000000.0);
                resultado.put("valorActual", valorActual);
                resultado.put("depGestion", depGestion);
                resultado.put("depAcumulada", depAcumulada);
                resultado.put("valorNeto", valorNeto);

                return ResponseEntity.ok(resultado);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "No se encontró el activo con código: " + codigo));
    }

    @Operation(summary = "Eliminar activo fijo (solo si está en ELABORADO)", tags = {"1. Activos Fijos"})
    @DeleteMapping("/activos/{codigo}")
    public ResponseEntity<?> eliminarActivo(@PathVariable String codigo) {
        for (int i = 0; i < activos.size(); i++) {
            Map a = (Map) activos.get(i);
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