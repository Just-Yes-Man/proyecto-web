package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import jakarta.annotation.PostConstruct;
import jakarta.faces.FacesException;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("oConsArticulos")
@ViewScoped
public class ConsultaArticulos implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int ARTICULOS_POR_PAGINA = 10;

    private String nombre = "";
    private String marca = "";
    private String tipo = "";
    private String[] marcas = new String[0];
    private String[] tipos = new String[0];
    private Articulo[] arrArticulo = new Articulo[0];
    private int paginaActual = 1;
    private int totalPaginas = 1;

    @PostConstruct
    public void inicializar() {
        try {
            Articulo articulo = new Articulo();
            marcas = articulo.buscarValoresFiltro("marca");
            tipos = articulo.buscarValoresFiltro("tipo");
            cargarPagina();
        } catch (Exception e) {
            throw new FacesException("No se pudo cargar el catálogo de artículos", e);
        }
    }

    public Articulo[] getLista() {
        return arrArticulo;
    }

    public void buscar() {
        paginaActual = 1;
        cargarPaginaConErrorVisible();
    }

    public void limpiar() {
        nombre = "";
        marca = "";
        tipo = "";
        paginaActual = 1;
        cargarPaginaConErrorVisible();
    }

    public void anterior() {
        if (paginaActual > 1) {
            paginaActual--;
            cargarPaginaConErrorVisible();
        }
    }

    public void siguiente() {
        if (paginaActual < totalPaginas) {
            paginaActual++;
            cargarPaginaConErrorVisible();
        }
    }

    private void cargarPaginaConErrorVisible() {
        try {
            cargarPagina();
        } catch (Exception e) {
            throw new FacesException("No se pudo actualizar el catálogo de artículos", e);
        }
    }

    private void cargarPagina() throws Exception {
        Articulo articulo = new Articulo();
        long totalArticulos = articulo.contarFiltrados(nombre, marca, tipo);
        totalPaginas = Math.max(1, (int) ((totalArticulos + ARTICULOS_POR_PAGINA - 1)
                / ARTICULOS_POR_PAGINA));
        paginaActual = Math.min(paginaActual, totalPaginas);
        int offset = (paginaActual - 1) * ARTICULOS_POR_PAGINA;
        arrArticulo = articulo.buscarPagina(nombre, marca, tipo, ARTICULOS_POR_PAGINA, offset);
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String[] getMarcas() { return marcas; }
    public String[] getTipos() { return tipos; }
    public int getPaginaActual() { return paginaActual; }
    public int getTotalPaginas() { return totalPaginas; }
}
