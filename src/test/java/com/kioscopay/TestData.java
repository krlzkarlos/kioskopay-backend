package com.kioscopay;

import com.kioscopay.entity.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Datos de prueba reutilizables (objetos dummy y stubs de entidades). */
public final class TestData {

    /** 1 de diciembre de 2026, 10:00 en Lima. */
    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), ZoneId.of("America/Lima"));

    private TestData() {
    }

    public static LocalDateTime ahora() {
        return LocalDateTime.now(CLOCK);
    }

    public static Rol rol(String nombre) {
        Rol rol = new Rol(nombre);
        rol.setIdRol(1);
        return rol;
    }

    public static Usuario usuario(long id, String correo, String rol) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setRol(rol(rol));
        u.setNombres("Juan");
        u.setApellidos("Pérez");
        u.setDni("4000000" + id);
        u.setCorreo(correo);
        u.setPasswordHash("hash");
        u.setActivo(true);
        u.setFechaRegistro(ahora());
        return u;
    }

    public static Alumno alumno(long id, Usuario padre) {
        Alumno a = new Alumno();
        a.setIdAlumno(id);
        a.setPadre(padre);
        a.setCodigoAlumno(String.format("AL-2026-%04d", id));
        a.setNombres("Sofía");
        a.setApellidos("Pérez");
        a.setGrado("3.º Primaria");
        a.setSeccion("A");
        a.setActivo(true);
        return a;
    }

    public static Billetera billetera(long id, Alumno alumno, String saldo, String limite) {
        Billetera b = new Billetera();
        b.setIdBilletera(id);
        b.setAlumno(alumno);
        b.setSaldo(new BigDecimal(saldo));
        b.setLimiteDiario(new BigDecimal(limite));
        b.setFechaActualizacion(ahora());
        return b;
    }

    public static Categoria categoria(int id, String nombre) {
        Categoria c = new Categoria(nombre);
        c.setIdCategoria(id);
        c.setActivo(true);
        return c;
    }

    public static Producto producto(long id, Categoria categoria, String nombre, String precio, int stock, int octogonos) {
        Producto p = new Producto();
        p.setIdProducto(id);
        p.setCategoria(categoria);
        p.setNombre(nombre);
        p.setPrecio(new BigDecimal(precio));
        p.setStock(stock);
        p.setOctogonos(octogonos);
        p.setEsSaludable(octogonos == 0);
        p.setActivo(true);
        return p;
    }

    public static Venta venta(long id, Alumno alumno, Usuario cajero, LocalDateTime fecha, EstadoVenta estado,
                              Producto producto, int cantidad) {
        Venta v = new Venta();
        v.setIdVenta(id);
        v.setAlumno(alumno);
        v.setCajero(cajero);
        v.setFecha(fecha);
        v.setEstado(estado);
        DetalleVenta d = new DetalleVenta();
        d.setProducto(producto);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(producto.getPrecio());
        d.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        v.agregarDetalle(d);
        v.setTotal(d.getSubtotal());
        return v;
    }
}
