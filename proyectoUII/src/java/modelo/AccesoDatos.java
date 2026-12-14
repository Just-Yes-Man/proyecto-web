package modelo;

import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Vector;

/**
 * Clase que realiza el acceso a la base de datos.
 * Connection settings are read from the DB_URL, DB_USER and DB_PASSWORD environment variables.
 * Autor: Beatriz A. Olivares Zepahua
 * Fecha: Enero 2004
 */
public final class AccesoDatos implements AutoCloseable {

        private static final String sUrl = System.getenv().getOrDefault(
            "DB_URL", "jdbc:postgresql://localhost:5432/tiendasw");
        private static final String sUsr = System.getenv().getOrDefault("DB_USER", "postgres");
        private static final String sPwd = System.getenv().getOrDefault("DB_PASSWORD", "postgres");
    private java.sql.Connection oConexion;  // La conexión
    
       public AccesoDatos() {
    }

    /**
     * Realiza la conexión a la base de datos.
     */
    public void conectar() throws Exception {
        Class.forName("org.postgresql.Driver");
        oConexion = DriverManager.getConnection(sUrl, sUsr, sPwd);
    }

    /**
     * Realiza la desconexión a la base de datos.
     */
    public void desconectar() throws Exception {
        if (oConexion != null) {
            oConexion.close();
            oConexion = null;
        }
    }

    @Override
    public void close() throws Exception {
        desconectar();
    }
        
    /**
     * Realiza una consulta a la base de datos y retorna un vector de resultados.
     */
    public synchronized Vector<Vector<Object>> ejecutarConsulta(String psQuery, Object... parametros) throws Exception {
        Vector<Vector<Object>> resultados;
        try (PreparedStatement statement = oConexion.prepareStatement(psQuery)) {
            asignarParametros(statement, parametros);
            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData metadata = resultSet.getMetaData();
                resultados = convierteAVector(resultSet, metadata, metadata.getColumnCount());
            }
        }
        return resultados;
    }
         
    /**
     * Realiza una petición de modificación de datos, retornando
     * un int con el número de registros afectados.
     */
    public synchronized int ejecutarComando(String psStatement, Object... parametros) throws Exception {
        return ejecutarComandos(new String[]{psStatement}, new Object[][]{parametros});
    }

    public synchronized int ejecutarComandos(String[] sentencias, Object[][] parametros) throws Exception {
        if (sentencias.length != parametros.length) {
            throw new IllegalArgumentException("Cada sentencia debe tener su conjunto de parámetros");
        }

        boolean autoCommitAnterior = oConexion.getAutoCommit();
        int registrosAfectados = 0;
        try {
            oConexion.setAutoCommit(false);
            for (int i = 0; i < sentencias.length; i++) {
                try (PreparedStatement statement = oConexion.prepareStatement(sentencias[i])) {
                    asignarParametros(statement, parametros[i]);
                    registrosAfectados += statement.executeUpdate();
                }
            }
            oConexion.commit();
            return registrosAfectados;
        } catch (SQLException exception) {
            try {
                oConexion.rollback();
            } catch (SQLException rollbackException) {
                exception.addSuppressed(rollbackException);
            }
            throw exception;
        } finally {
            oConexion.setAutoCommit(autoCommitAnterior);
        }
    }

    private void asignarParametros(PreparedStatement statement, Object[] parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object parametro = parametros[i];
            if (parametro instanceof Date fecha) {
                statement.setObject(i + 1, fecha.toLocalDate());
            } else if (parametro instanceof java.util.Date fecha) {
                LocalDate localDate = fecha.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
                statement.setObject(i + 1, localDate);
            } else {
                statement.setObject(i + 1, parametro);
            }
        }
    }
        
    /**
     * Recorre un result set y entrega el vector resultante.
     */
    private synchronized Vector<Vector<Object>> convierteAVector(ResultSet rset,
                                              ResultSetMetaData rsmd,
                                              int nNumCols ) 
            throws Exception {
        Vector<Vector<Object>> vrset = new Vector<>();
        Vector<Object> vrsettmp = null;
        int i=0;
        
        while (rset.next()) {
            vrsettmp = new Vector<>();
            for (i = 1; i <= nNumCols; i++) {   

                switch (rsmd.getColumnType(i)) {
                case Types.REAL:
                    vrsettmp.addElement(Float.valueOf(rset.getFloat(i)));
                    break;
                case Types.CHAR:
                case Types.VARCHAR:
                    String varchar = "" + doubleQuote(rset.getString(i));
                    vrsettmp.addElement(varchar);
                    break;
                case Types.INTEGER:
                    vrsettmp.addElement(Long.valueOf(rset.getLong(i)));
                    break;
                case Types.SMALLINT:
                    vrsettmp.addElement(Integer.valueOf(rset.getInt(i)));
                    break;
                case Types.BIGINT:
                case Types.NUMERIC:
                case Types.DECIMAL:
                case Types.DOUBLE:
                    vrsettmp.addElement(Double.valueOf(rset.getDouble(i)));
                    break;
                case Types.DATE:
                    Date fecha = rset.getDate(i);
                    vrsettmp.addElement(fecha == null ? null : Date.valueOf(fecha.toLocalDate()));
                    break;
                case Types.TIME:
                case Types.TIMESTAMP:
                    java.sql.Timestamp timestamp = rset.getTimestamp(i);
                    vrsettmp.addElement(timestamp == null ? null : new Date(timestamp.getTime()));
                    break;
               default:
                    String str = "" + rset.getString(i);
                    vrsettmp.addElement(str);
                } //switch  
            }  //for
            vrset.addElement(vrsettmp);
        } //while
        return vrset;
    }
        
    /**
     * Imprime en forma adecuada este objeto.
     * @return String los datos del objeto.
     */
    @Override
    public String toString() {
        StringBuffer s = new StringBuffer();
        s.append("Class = DataAccess \n");
        s.append("    static sUrl  = " + sUrl + "\n");
        s.append("    static sUsr = " + sUsr + "\n");
        s.append("    oConexion = " + oConexion + "\n");
        return s.toString();
    }
    
    /**
     * Si la cadena contiene comillas en la base de datos, convierte a código.
     * @return String cadena sin las comillas internas.
     */
	private String doubleQuote(String psCadena){
		if(psCadena == null){
			psCadena = "";
		}
		String CadenaEntrada="";
		if(psCadena.equals("")){
			return psCadena;
		} else if(psCadena.equals("\"")){
			return "&quot;";
		} else {
			int indice = -2;
			CadenaEntrada=psCadena;
			while((indice = CadenaEntrada.indexOf("\"",indice+2))!=-1)
				CadenaEntrada=CadenaEntrada.substring(0,CadenaEntrada.indexOf("\"",indice))+"&quot;"+CadenaEntrada.substring(CadenaEntrada.indexOf("\"",indice)+1);
		}
		return CadenaEntrada;
	}
}