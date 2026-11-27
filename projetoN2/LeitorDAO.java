package dao;

import exception.BibliotecaException;
import model.Leitor;
import java.sql.*;
import java.util.*;

public class LeitorDAO {
    public void inserir(Leitor l) throws BibliotecaException {
        String sql = "INSERT INTO leitor (nome, cpf, email, telefone) VALUES (?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getNome());
            ps.setString(2, l.getCpf());
            ps.setString(3, l.getEmail());
            ps.setString(4, l.getTelefone());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) l.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao inserir leitor: " + e.getMessage(), e);
        }
    }

    public void atualizar(Leitor l) throws BibliotecaException {
        String sql = "UPDATE leitor SET nome=?, cpf=?, email=?, telefone=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getNome());
            ps.setString(2, l.getCpf());
            ps.setString(3, l.getEmail());
            ps.setString(4, l.getTelefone());
            ps.setInt(5, l.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao atualizar leitor: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws BibliotecaException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM leitor WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao excluir leitor: " + e.getMessage(), e);
        }
    }

    public List<Leitor> listar() throws BibliotecaException {
        List<Leitor> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM leitor ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Leitor l = new Leitor(rs.getString("nome"), rs.getString("cpf"),
                        rs.getString("email"), rs.getString("telefone"));
                l.setId(rs.getInt("id"));
                lista.add(l);
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao listar leitores: " + e.getMessage(), e);
        }
        return lista;
    }
}