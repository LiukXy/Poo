package dao;

import exception.BibliotecaException;
import model.*;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class ReservaDAO {
    public void inserir(Reserva r) throws BibliotecaException {
        String sql = "INSERT INTO reserva (leitor_id, obra_id, data_reserva, ativa) VALUES (?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getLeitor().getId());
            ps.setInt(2, r.getObra().getId());
            
                ps.setString(3, r.getDataReserva().toString()); 
                ps.setBoolean(4, r.isAtiva());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) r.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao inserir reserva: " + e.getMessage(), e);
        }
    }

    public void cancelar(int id) throws BibliotecaException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE reserva SET ativa=FALSE WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao cancelar reserva: " + e.getMessage(), e);
        }
    }

    public List<Reserva> listar() throws BibliotecaException {
        List<Reserva> lista = new ArrayList<>();
        String sql =
            "SELECT r.*, l.nome AS leitor_nome, l.cpf AS leitor_cpf, l.email, l.telefone, " +
            " o.titulo, o.autor, o.isbn, o.ano " +
            "FROM reserva r " +
            "JOIN leitor l ON l.id = r.leitor_id " +
            "JOIN obra o ON o.id = r.obra_id " +
            "ORDER BY r.id DESC";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Leitor l = new Leitor(rs.getString("leitor_nome"), rs.getString("leitor_cpf"),
                        rs.getString("email"), rs.getString("telefone"));
                l.setId(rs.getInt("leitor_id"));

                Obra o = new Obra(rs.getString("titulo"), rs.getString("autor"),
                        rs.getString("isbn"), rs.getInt("ano"));
                o.setId(rs.getInt("obra_id"));
              
                Reserva r = new Reserva(l, o, LocalDate.parse(rs.getString("data_reserva")));
                r.setId(rs.getInt("id"));
                r.setAtiva(rs.getBoolean("ativa"));
                lista.add(r);
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao listar reservas: " + e.getMessage(), e);
        }
        return lista;
    }
}