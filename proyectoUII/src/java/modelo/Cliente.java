package modelo;

import java.util.Vector;

public class Cliente extends Usuario {
    private String nombreUsuario;
    private String apellidoP;
    private String apellidoM;
    private String telefonoF;
    private String telefonoC;
    private String correoE;
    
    public String getNombreUsuario() { return this.nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getApellidoP() { return this.apellidoP; }
    public void setApellidoP(String apellidoP) { this.apellidoP = apellidoP; }
    public String getApellidoM() { return this.apellidoM; }
    public void setApellidoM(String apellidoM) { this.apellidoM = apellidoM; }
    public String getTelefonoF() { return this.telefonoF; }
    public void setTelefonoF(String telefonoF) { this.telefonoF = telefonoF; }
    public String getTelefonoC() { return this.telefonoC; }
    public void setTelefonoC(String telefonoC) { this.telefonoC = telefonoC; }
    public String getCorreoE() { return this.correoE; }
    public void setCorreoE(String correoE) { this.correoE = correoE; }
    
    public boolean buscarCvePwd()throws Exception {
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Cliente.buscar: error de programación, falta indicar clave o contraseña");
        }

        Vector<Vector<Object>> resultados;
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            resultados = accesoDatos.ejecutarConsulta(
                    "select clave, psswd, nombreUsuario, apellidoP, apellidoM, telefonoF, telefonoC, correoE "
                    + "from cliente natural join usuario where clave = ? and psswd = ? and tipo = 1",
                    this.clave, this.psswd);
        }
        if (resultados.size() == 1) {
            Vector<Object> fila = resultados.elementAt(0);
            this.clave = (String) fila.elementAt(0);
            this.psswd = (String) fila.elementAt(1);
            this.nombreUsuario = (String) fila.elementAt(2);
            this.apellidoP = (String) fila.elementAt(3);
            this.apellidoM = (String) fila.elementAt(4);
            this.telefonoF = (String) fila.elementAt(5);
            this.telefonoC = (String) fila.elementAt(6);
            this.correoE = (String) fila.elementAt(7);
            return true;
        }
        return false;
    }
    
    public int insertar() throws Exception {
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Cliente.insertar: error de programación, faltan datos");
        }
        try (AccesoDatos accesoDatos = new AccesoDatos()) {
            accesoDatos.conectar();
            return accesoDatos.ejecutarComandos(
                    new String[]{
                        "insert into usuario (clave, psswd, tipo) values (?, ?, 1)",
                        "insert into cliente (clave, nombreUsuario, apellidoP, apellidoM, telefonoF, telefonoC, correoE) "
                        + "values (?, ?, ?, ?, ?, ?, ?)"
                    },
                    new Object[][]{
                        {this.clave, this.psswd},
                        {this.clave, this.nombreUsuario, this.apellidoP, this.apellidoM,
                            this.telefonoF, this.telefonoC, this.correoE}
                    });
        }
    }
}