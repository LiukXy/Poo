package dao;

import exception.BibliotecaException;
import model.Funcionario;
import java.sql.*;
import java.util.*;

public class FuncionarioDAO {
    public void inserir(Funcionario f) throws BibliotecaException {
        String sql = "INSERT INTO funcionario (nome, cpf, matricula, cargo) VALUES (?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNome());
            ps.setString(2, f.getCpf());
            ps.setString(3, f.getMatricula());
            ps.setString(4, f.getCargo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) f.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao inserir funcionário: " + e.getMessage(), e);
        }
    }

    public void atualizar(Funcionario f) throws BibliotecaException {
        String sql = "UPDATE funcionario SET nome=?, cpf=?, matricula=?, cargo=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNome());
            ps.setString(2, f.getCpf());
            ps.setString(3, f.getMatricula());
            ps.setString(4, f.getCargo());
            ps.setInt(5, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao atualizar funcionário: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws BibliotecaException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM funcionario WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao excluir funcionário: " + e.getMessage(), e);
        }
    }

    public List<Funcionario> listar() throws BibliotecaException {
        List<Funcionario> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM funcionario ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Funcionario f = new Funcionario(rs.getString("nome"), rs.getString("cpf"),
                        rs.getString("matricula"), rs.getString("cargo"));
                f.setId(rs.getInt("id"));
                lista.add(f);
            }
        } catch (SQLException e) {
            throw new BibliotecaException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }
}