package com.cibertec.ferremarket.controller;

import com.cibertec.ferremarket.model.Producto;
import com.cibertec.ferremarket.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    private final String RUTA_IMAGENES = "C:/imagenes ferreteria/";

    @GetMapping
    public String mostrarProductos(Model model) {
        List<Producto> productos = productoService.listarTodos();
        model.addAttribute("productos", productos);
        return "VistaAdmin/productos"; // Asegúrate que esté en templates/VistaAdmin/productos.html
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("producto", new Producto());
        return "VistaAdmin/formulario_producto"; // Asegúrate que esté en templates/VistaAdmin/formulario_producto.html
    }

    @PostMapping("/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
                                  @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
                                  RedirectAttributes redirectAttrs) {

        try {
            if (imagenFile != null && !imagenFile.isEmpty()) {
                String extension = getExtension(imagenFile.getOriginalFilename());
                String nombreUnico = UUID.randomUUID().toString() + "." + extension;
                Path rutaCompleta = Paths.get(RUTA_IMAGENES + nombreUnico);
                Files.write(rutaCompleta, imagenFile.getBytes());
                producto.setImagen(nombreUnico);
            } else {
                producto.setImagen("default.jpg");
            }

            productoService.guardar(producto);
            redirectAttrs.addFlashAttribute("mensaje", "Producto guardado correctamente");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al guardar el producto");
        }

        return "redirect:/admin/productos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        Producto producto = productoService.obtenerPorId(id);

        if (producto != null) {
            String nombreImagen = producto.getImagen();
            if (nombreImagen != null && !nombreImagen.equals("default.jpg")) {
                Path rutaImagen = Paths.get(RUTA_IMAGENES + nombreImagen);
                try {
                    Files.deleteIfExists(rutaImagen);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            productoService.eliminar(id);
            redirectAttrs.addFlashAttribute("mensaje", "Producto eliminado correctamente");
        } else {
            redirectAttrs.addFlashAttribute("error", "Producto no encontrado");
        }

        return "redirect:/admin/productos";
    }

    private String getExtension(String nombreArchivo) {
        int punto = nombreArchivo.lastIndexOf('.');
        return (punto > 0) ? nombreArchivo.substring(punto + 1) : "";
    }

    @GetMapping("/test")
    public String test() {
        return "VistaAdmin/test"; // Asegúrate que esté en templates/VistaAdmin/test.html
    }
}
