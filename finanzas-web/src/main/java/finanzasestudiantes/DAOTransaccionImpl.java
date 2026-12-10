package finanzasestudiantes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DAOTransaccionImpl implements IDAOTransaccion {
    
    @Override
    public void crear(Transaccion t) {
        String sql = "INSERT INTO Transacciones (monto, descripcion, tipo, categoria) VALUES (?, ?, ?, ?)";
        try {
            Connection con = ConexionBD.getInstancia().getConexion();
            if (con == null) return; 
            
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setDouble(1, t.getMonto());
            pstmt.setString(2, t.getDescripcion());
            pstmt.setString(3, t.getTipo());
            pstmt.setString(4, t.getCategoria().getNombre());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Error guardando en BD: " + e.getMessage());
        }
    }

    @Override
    public List<Transaccion> listar() {
        List<Transaccion> lista = new ArrayList<>();
        String sql = "SELECT id, monto, descripcion, tipo, categoria FROM Transacciones";
        
        try {
            Connection con = ConexionBD.getInstancia().getConexion();
            if (con == null) {
                System.out.println("No hay conexión a la base de datos.");
                return lista; 
            }
            
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("id");
                double monto = rs.getDouble("monto");
                String descripcion = rs.getString("descripcion");
                String tipo = rs.getString("tipo");
                String nombreCategoria = rs.getString("categoria");
                
                Categoria categoria = new Categoria(nombreCategoria);
                
                Transaccion transaccion;
                if ("INGRESO".equalsIgnoreCase(tipo)) {
                    transaccion = new Ingreso(id, monto, descripcion, categoria);
                } else {
                    transaccion = new Gasto(id, monto, descripcion, categoria);
                }
                
                lista.add(transaccion);
            }
            
        } catch (SQLException e) {
            System.out.println("Error al listar las transacciones: " + e.getMessage());
        }
        
        return lista;
    }
}