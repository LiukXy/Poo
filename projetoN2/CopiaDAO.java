package dao;

import exception.BibliotecaException;
import model.Copia;
import model.Obra;
import java.sql.*;
import java.util.*;

public class CopiaDAO {
    public void inserir(Copia cp) throws BibliotecaException {
        String sql = "INSERT INTO copia (obra_id, codigo, disponivel) VALUES (?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cp.getObra().getId());
            ps.setString(2, cp.getCodigo());
            ps.setBoolean(3, cp.isDisponivel());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) cp.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao inserir cópia: " + e.getMessage(), e);
        }
    }

    public void atualizar(Copia cp) throws BibliotecaException {
        String sql = "UPDATE copia SET obra_id=?, codigo=?, disponivel=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, cp.getObra().getId());
            ps.setString(2, cp.getCodigo());
            ps.setBoolean(3, cp.isDisponivel());
            ps.setInt(4, cp.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao atualizar cópia: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws BibliotecaException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM copia WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao excluir cópia: " + e.getMessage(), e);
        }
    }

    public void atualizarDisponibilidade(int id, boolean disponivel) throws BibliotecaException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE copia SET disponivel=? WHERE id=?")) {
            ps.setBoolean(1, disponivel);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao atualizar disponibilidade: " + e.getMessage(), e);
        }
    }

    public List<Copia> listar() throws BibliotecaException {
        List<Copia> lista = new ArrayList<>();
        String sql = "SELECT c.*, o.titulo, o.autor, o.isbn, o.ano " +
                     "FROM copia c JOIN obra o ON o.id = c.obra_id ORDER BY c.codigo";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Obra o = new Obra(rs.getString("titulo"), rs.getString("autor"),
                        rs.getString("isbn"), rs.getInt("ano"));
                o.setId(rs.getInt("obra_id"));
                Copia cp = new Copia(rs.getString("codigo"), o);
                cp.setId(rs.getInt("id"));
                cp.setDisponivel(rs.getBoolean("disponivel"));
                lista.add(cp);
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao listar cópias: " + e.getMessage(), e);
        }
        return lista;
    }
}