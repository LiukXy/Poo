package dao;

import exception.BibliotecaException;
import model.Obra;
import java.sql.*;
import java.util.*;

public class ObraDAO {
    public void inserir(Obra o) throws BibliotecaException {
        String sql = "INSERT INTO obra (titulo, autor, isbn, ano) VALUES (?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getTitulo());
            ps.setString(2, o.getAutor());
            ps.setString(3, o.getIsbn());
            ps.setInt(4, o.getAno());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) o.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao inserir obra: " + e.getMessage(), e);
        }
    }

    public void atualizar(Obra o) throws BibliotecaException {
        String sql = "UPDATE obra SET titulo=?, autor=?, isbn=?, ano=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getTitulo());
            ps.setString(2, o.getAutor());
            ps.setString(3, o.getIsbn());
            ps.setInt(4, o.getAno());
            ps.setInt(5, o.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao atualizar obra: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws BibliotecaException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM obra WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao excluir obra: " + e.getMessage(), e);
        }
    }

    public List<Obra> listar() throws BibliotecaException {
        List<Obra> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM obra ORDER BY titulo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Obra o = new Obra(rs.getString("titulo"), rs.getString("autor"),
                        rs.getString("isbn"), rs.getInt("ano"));
                o.setId(rs.getInt("id"));
                lista.add(o);
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao listar obras: " + e.getMessage(), e);
        }
        return lista;
    }

    public Obra buscarPorId(int id) throws BibliotecaException {
        String sql = "SELECT * FROM obra WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Obra o = new Obra(rs.getString("titulo"), rs.getString("autor"),
                            rs.getString("isbn"), rs.getInt("ano"));
                    o.setId(rs.getInt("id"));
                    return o;
                }
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao buscar obra: " + e.getMessage(), e);
        }
        return null;
    }
}