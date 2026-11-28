package com.mamaniazurduyjosefelipe.examen_final_ufv.controller;

import io.swagger.v3.oas.annotations.Operation;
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
    public List listarUnidades() {
        return unidades;
    }

    @Operation(summary = "Registrar Unidad Administrativa", tags = {"7. Administrar Unidad"})
    @PostMapping("/unidades")
    public Map crearUnidad(@RequestBody Map unidad) {
        unidades.add(unidad);
        return unidad;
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