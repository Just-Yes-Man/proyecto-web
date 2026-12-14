package modelo;

import java.io.Serializable;
import java.util.Vector;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String clave;
    protected String psswd;
    
    public void setClave(String clave) { this.clave = clave; }
    public String getClave() { return this.clave; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getPsswd() { return this.psswd; }
    
    public boolean buscarCvePwd()throws Exception {
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Usuario.buscar: error de programación, falta indicar clave o contraseña");
        }

        Vector<Vector<Object>> resultados;
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            resultados = accesoDatos.ejecutarConsulta(
                    "select clave, psswd from usuario where clave = ? and psswd = ? and tipo = 0",
                    this.clave, this.psswd);
        }
        if (resultados.size() == 1) {
            Vector<Object> fila = resultados.elementAt(0);
            this.clave = (String) fila.elementAt(0);
            this.psswd = (String) fila.elementAt(1);
            return true;
        }
        return false;
    }
    
    public int insertar() throws Exception {
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Usuario.insertar: error de programación, faltan datos");
        }
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            return accesoDatos.ejecutarComando(
                    "insert into usuario (clave, psswd, tipo) values (?, ?, 0)",
                    this.clave, this.psswd);
        }
    }
}