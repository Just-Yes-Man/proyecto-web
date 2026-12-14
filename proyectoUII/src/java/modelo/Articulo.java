package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

public class Articulo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String clave;
    private String nombre;
    private String marca;
    private Date fechaSalida;
    private String tipo;
    private float precio;
    private int existencia;
    private String requisitosHW;
    private String requisitosSW;
    private String descripcion;
    private String imagen;
    private int bajaLogica = 0;
    
    public String getClave() { return this.clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombre() { return this.nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return this.marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public Date getFechaSalida() { return this.fechaSalida; }
    public void setFechaSalida(Date fechaSalida) { this.fechaSalida = fechaSalida; }
    public String getTipo() { return this.tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public float getPrecio() { return this.precio; }
    public void setPrecio(float precio) { this.precio = precio; }
    public int getExistencia() { return this.existencia; }
    public void setExistencia(int existencia) { this.existencia = existencia; }
    public String getRequisitosHW() { return this.requisitosHW; }
    public void setRequisitosHW(String requisitosHW) { this.requisitosHW = requisitosHW; }
    public String getRequisitosSW() { return this.requisitosSW; }
    public void setRequisitosSW(String requisitosSW) { this.requisitosSW = requisitosSW; }
    public String getDescripcion() { return this.descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return this.imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getBajaLogica() { return this.bajaLogica; }
    public void setBajaLogica(int bajaLogica) { this.bajaLogica = bajaLogica; }
    
    public Articulo[] buscarTodos()throws Exception{
        Articulo[] arrRet = null;
        Vector<Vector<Object>> rst;

        String sQuery = "select clave, nombre, marca, fechaSalida, tipo, precio, existencia," +
                " requisitosHW, requisitosSW, descripcion, imagen, bajalogica" +
                " from  articulo where bajalogica=0;";

        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            rst = accesoDatos.ejecutarConsulta(sQuery);
        }
        if (!rst.isEmpty()) {
            arrRet = convertirArticulos(rst);
        }
	
        return arrRet;
    }

    public Articulo[] buscarPagina(String nombre, String marca, String tipo, int limite, int offset)
            throws Exception {
        List<Object> parametros = new ArrayList<>();
        String sQuery = "select clave, nombre, marca, fechaSalida, tipo, precio, existencia, "
                + "requisitosHW, requisitosSW, descripcion, imagen, bajalogica from articulo"
                + agregarFiltros(nombre, marca, tipo, parametros)
                + " order by clave limit ? offset ?";
        parametros.add(limite);
        parametros.add(offset);

        Vector<Vector<Object>> resultados;
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            resultados = accesoDatos.ejecutarConsulta(sQuery, parametros.toArray());
        }
        return convertirArticulos(resultados);
    }

    public long contarFiltrados(String nombre, String marca, String tipo) throws Exception {
        List<Object> parametros = new ArrayList<>();
        String sQuery = "select count(*) from articulo" + agregarFiltros(nombre, marca, tipo, parametros);
        Vector<Vector<Object>> resultados;
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            resultados = accesoDatos.ejecutarConsulta(sQuery, parametros.toArray());
        }
        return ((Number) resultados.elementAt(0).elementAt(0)).longValue();
    }

    public String[] buscarValoresFiltro(String campo) throws Exception {
        String columna = switch (campo) {
            case "marca" -> "marca";
            case "tipo" -> "tipo";
            default -> throw new IllegalArgumentException("Campo de filtro no válido");
        };
        String sQuery = "select distinct " + columna + " from articulo where bajalogica = 0"
                + " and " + columna + " is not null and " + columna + " <> '' order by " + columna;
        Vector<Vector<Object>> resultados;
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            resultados = accesoDatos.ejecutarConsulta(sQuery);
        }
        String[] valores = new String[resultados.size()];
        for (int i = 0; i < resultados.size(); i++) {
            valores[i] = (String) resultados.elementAt(i).elementAt(0);
        }
        return valores;
    }

    private String agregarFiltros(String nombre, String marca, String tipo, List<Object> parametros) {
        StringBuilder filtros = new StringBuilder(" where bajalogica = 0");
        if (nombre != null && !nombre.isBlank()) {
            filtros.append(" and lower(nombre) like lower(?)");
            parametros.add("%" + nombre.trim() + "%");
        }
        if (marca != null && !marca.isBlank()) {
            filtros.append(" and marca = ?");
            parametros.add(marca);
        }
        if (tipo != null && !tipo.isBlank()) {
            filtros.append(" and tipo = ?");
            parametros.add(tipo);
        }
        return filtros.toString();
    }

    private Articulo[] convertirArticulos(Vector<Vector<Object>> resultados) {
        Articulo[] articulos = new Articulo[resultados.size()];
        for (int i = 0; i < resultados.size(); i++) {
            Vector<Object> fila = resultados.elementAt(i);
            Articulo articulo = new Articulo();
            articulo.setClave((String) fila.elementAt(0));
            articulo.setNombre((String) fila.elementAt(1));
            articulo.setMarca((String) fila.elementAt(2));
            articulo.setFechaSalida((Date) fila.elementAt(3));
            articulo.setTipo((String) fila.elementAt(4));
            articulo.setPrecio(((Float) fila.elementAt(5)).floatValue());
            articulo.setExistencia(((Long) fila.elementAt(6)).intValue());
            articulo.setRequisitosHW((String) fila.elementAt(7));
            articulo.setRequisitosSW((String) fila.elementAt(8));
            articulo.setDescripcion((String) fila.elementAt(9));
            articulo.setImagen((String) fila.elementAt(10));
            articulo.setBajaLogica(((Integer) fila.elementAt(11)).intValue());
            articulos[i] = articulo;
        }
        return articulos;
    }
    
    public boolean buscar() throws Exception {
        if (this.clave == null || this.clave.equals("")) {
            throw new Exception("Articulo.buscar: error de programación, falta indicar clave");
        }

        Vector<Vector<Object>> resultados;
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            resultados = accesoDatos.ejecutarConsulta(
                    "select clave, nombre, marca, fechaSalida, tipo, precio, existencia, requisitosHW, "
                    + "requisitosSW, descripcion, imagen, bajalogica from articulo where clave = ? and bajalogica = 0",
                    this.clave);
        }
        if (resultados.size() != 1) {
            return false;
        }
        Vector<Object> fila = resultados.elementAt(0);
        clave = (String) fila.elementAt(0);
        nombre = (String) fila.elementAt(1);
        marca = (String) fila.elementAt(2);
        fechaSalida = (Date) fila.elementAt(3);
        tipo = (String) fila.elementAt(4);
        precio = ((Float) fila.elementAt(5)).floatValue();
        existencia = ((Long) fila.elementAt(6)).intValue();
        requisitosHW = (String) fila.elementAt(7);
        requisitosSW = (String) fila.elementAt(8);
        descripcion = (String) fila.elementAt(9);
        imagen = (String) fila.elementAt(10);
        bajaLogica = ((Integer) fila.elementAt(11)).intValue();
        return true;
    }
    
    public int insertar() throws Exception{
        int nRet = 0;
        if(this.imagen == null || this.imagen.equals(""))
            this.imagen = this.clave;

        if (this.clave == null || this.clave.equals("") ||
                this.nombre == null || this.clave.equals("") ||
                this.marca == null || this.marca.equals("") ||
                this.fechaSalida == null || this.fechaSalida.equals("") ||
                this.tipo == null || this.tipo.equals("") ||
                this.precio == 0 ||
                this.requisitosHW == null || this.requisitosHW.equals("") ||
                this.requisitosSW == null || this.requisitosSW.equals("") ||
                this.descripcion == null || this.descripcion.equals("") ||
                this.imagen == null || this.imagen.equals("") ||
                (this.bajaLogica < 0 || this.bajaLogica > 1)) {
            throw new Exception("Articulo.insertar: error de programación, faltan datos");
	} else {
            String sQuery = "insert into articulo(clave, nombre, marca, fechasalida, tipo, precio, existencia, "
                    + "requisitosHW, requisitosSW, descripcion, imagen, bajaLogica) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
            try (AccesoDatos accesoDatos = new AccesoDatos()) {
                accesoDatos.conectar();
                nRet = accesoDatos.ejecutarComando(sQuery, this.clave, this.nombre, this.marca,
                        this.fechaSalida, this.tipo, this.precio, this.existencia, this.requisitosHW,
                        this.requisitosSW, this.descripcion, this.imagen);
            }
	}
        return nRet;
    }
    
    public int modificar() throws Exception{
        int nRet = 0;
        if (this.clave == null || this.clave.equals("") ||
                this.nombre == null || this.nombre.equals("") ||
                this.marca == null || this.marca.equals("") ||
                this.fechaSalida == null ||
                this.tipo == null || this.tipo.equals("") ||
                this.precio == 0 ||
                this.existencia == 0 ||
                this.requisitosHW == null || this.requisitosHW.equals("") ||
                this.requisitosSW == null || this.requisitosSW.equals("") ||
                this.descripcion == null || this.descripcion.equals("") ||
                this.imagen == null || this.imagen.equals("") ||
                (this.bajaLogica < 0 && this.bajaLogica > 1)) {
            throw new Exception("Articulo.insertar: error de programación, faltan datos");
        } else {
            System.out.println("A: " + this.fechaSalida);
            java.util.GregorianCalendar gc = new java.util.GregorianCalendar();
            gc.setTime((java.util.Date)this.fechaSalida);
            gc.set(java.util.Calendar.DAY_OF_MONTH, gc.get(java.util.Calendar.DAY_OF_MONTH)+1);
            this.fechaSalida = gc.getTime();
            System.out.println("D: " + this.fechaSalida);
            
            String sQuery = "update articulo set nombre = ?, marca = ?, fechasalida = ?, tipo = ?, precio = ?, "
                    + "existencia = ?, requisitosHW = ?, requisitosSW = ?, descripcion = ?, imagen = ?, "
                    + "bajaLogica = ? where clave = ?";
            try (AccesoDatos accesoDatos = new AccesoDatos()) {
                accesoDatos.conectar();
                nRet = accesoDatos.ejecutarComando(sQuery, this.nombre, this.marca, this.fechaSalida,
                        this.tipo, this.precio, this.existencia, this.requisitosHW, this.requisitosSW,
                        this.descripcion, this.imagen, this.bajaLogica, this.clave);
            }
	}
        return nRet;
    }
    
    
    /**
     * Elimina un usuario del repositorio
     * Regresa el número de registros afectados (modificados)
     **/
    public int eliminar() throws Exception{
    int nRet = 0;
    String sQuery;

        if (this.clave == null || this.clave.equals("")) {
            throw new Exception("Articulo.eliminar: error de programación, faltan datos");
	}
	else {
            sQuery = "update articulo set bajaLogica = 1 where clave = ?";
            try (AccesoDatos accesoDatos = new AccesoDatos()) {
                accesoDatos.conectar();
                nRet = accesoDatos.ejecutarComando(sQuery, this.clave);
            }
	}
        return nRet;
    }
    
    public boolean isDisponible() {
        return (this.fechaSalida.before(new java.util.GregorianCalendar().getTime()) && this.existencia > 0);
    }
    public boolean isPublicado() {
        return this.fechaSalida.before(new java.util.GregorianCalendar().getTime());
    }
    
    private String msg = "Apartar";
    private String idChck;
    
    public String getMsg() {
        if(isDisponible())
            msg = "Agregar al carrito";
        return msg;
    }
    public String getChk() {
        if(isDisponible())
            idChck = "cbCantidad";
        else
            idChck = "cbApartado";
        return idChck;
    }
}