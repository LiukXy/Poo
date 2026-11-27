package dao;

import exception.BibliotecaException;
import model.*;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class EmprestimoDAO {
    public void inserir(Emprestimo e) throws BibliotecaException {
        String sql = "INSERT INTO emprestimo (leitor_id, copia_id, funcionario_id, " +
                     "data_emprestimo, data_prevista, data_devolucao) VALUES (?,?,?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getLeitor().getId());
            ps.setInt(2, e.getCopia().getId());
            ps.setInt(3, e.getFuncionario().getId());
      
                ps.setString(4, e.getDataEmprestimo().toString()); 
                ps.setString(5, e.getDataPrevista().toString());
                ps.setString(6, e.getDataDevolucao() == null ? null : e.getDataDevolucao().toString());//ta separado por causa da data
                ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) e.setId(rs.getInt(1));
            }
        } catch (SQLException ex) {
            throw new BibliotecaException("Erro ao registrar empréstimo: " + ex.getMessage(), ex);
        }
    }

            public void registrarDevolucao(int id) throws BibliotecaException {
                String sql = "UPDATE emprestimo SET data_devolucao=? WHERE id=?";
                try (Connection c = ConnectionFactory.getConnection();
                    PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, LocalDate.now().toString()); // <--- Mudou aqui
                    ps.setInt(2, id);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    throw new BibliotecaException("Erro ao registrar devolução: " + e.getMessage(), e);
                }
            }
    public List<Emprestimo> listar() throws BibliotecaException {
        List<Emprestimo> lista = new ArrayList<>();
        String sql =
            "SELECT e.*, " +
            " l.nome AS leitor_nome, l.cpf AS leitor_cpf, l.email, l.telefone, " +
            " f.nome AS func_nome, f.cpf AS func_cpf, f.matricula, f.cargo, " +
            " c.codigo AS copia_codigo, c.disponivel, " +
            " o.id AS obra_id, o.titulo, o.autor, o.isbn, o.ano " +
            "FROM emprestimo e " +
            "JOIN leitor l ON l.id = e.leitor_id " +
            "JOIN funcionario f ON f.id = e.funcionario_id " +
            "JOIN copia c ON c.id = e.copia_id " +
            "JOIN obra o ON o.id = c.obra_id " +
            "ORDER BY e.id DESC";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Leitor leitor = new Leitor(rs.getString("leitor_nome"), rs.getString("leitor_cpf"),
                        rs.getString("email"), rs.getString("telefone"));
                leitor.setId(rs.getInt("leitor_id"));

                Funcionario func = new Funcionario(rs.getString("func_nome"), rs.getString("func_cpf"),
                        rs.getString("matricula"), rs.getString("cargo"));
                func.setId(rs.getInt("funcionario_id"));

                Obra obra = new Obra(rs.getString("titulo"), rs.getString("autor"),
                        rs.getString("isbn"), rs.getInt("ano"));
                obra.setId(rs.getInt("obra_id"));

                Copia copia = new Copia(rs.getString("copia_codigo"), obra);
                copia.setId(rs.getInt("copia_id"));
                copia.setDisponivel(rs.getBoolean("disponivel"));

                Emprestimo e = new Emprestimo(leitor, copia, func,
                java.time.LocalDate.parse(rs.getString("data_emprestimo")),
                java.time.LocalDate.parse(rs.getString("data_prevista")));
                e.setId(rs.getInt("id"));

                String devStr = rs.getString("data_devolucao");
                if (devStr != null && !devStr.trim().isEmpty()) {
                e.setDataDevolucao(java.time.LocalDate.parse(devStr));
                }
                lista.add(e);
            }
        } catch (SQLException ex) {
            throw new BibliotecaException("Erro ao listar empréstimos: " + ex.getMessage(), ex);
        }
        return lista;
    }
}