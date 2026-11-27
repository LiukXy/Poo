import java.sql.Connection;
import java.sql.Statement;
import dao.ConnectionFactory;

public class InicializadorBanco {
    public static void main(String[] args) {
        String[] sqls = {
            "CREATE TABLE IF NOT EXISTS leitor (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  nome TEXT NOT NULL," +
            "  cpf TEXT UNIQUE NOT NULL," +
            "  email TEXT," +
            "  telefone TEXT" +
            ");",
            "CREATE TABLE IF NOT EXISTS funcionario (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  nome TEXT NOT NULL," +
            "  cpf TEXT UNIQUE NOT NULL," +
            "  matricula TEXT UNIQUE NOT NULL," +
            "  cargo TEXT" +
            ");",
            "CREATE TABLE IF NOT EXISTS obra (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  titulo TEXT NOT NULL," +
            "  autor TEXT," +
            "  isbn TEXT," +
            "  ano INTEGER" +
            ");",
            "CREATE TABLE IF NOT EXISTS copia (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  obra_id INTEGER NOT NULL," +
            "  codigo TEXT UNIQUE NOT NULL," +
            "  disponivel INTEGER DEFAULT 1," +
            "  FOREIGN KEY (obra_id) REFERENCES obra(id)" +
            ");",
            "CREATE TABLE IF NOT EXISTS emprestimo (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  leitor_id INTEGER NOT NULL," +
            "  copia_id INTEGER NOT NULL," +
            "  funcionario_id INTEGER NOT NULL," +
            "  data_emprestimo TEXT NOT NULL," +
            "  data_prevista TEXT NOT NULL," +
            "  data_devolucao TEXT," +
            "  FOREIGN KEY (leitor_id) REFERENCES leitor(id)," +
            "  FOREIGN KEY (copia_id) REFERENCES copia(id)," +
            "  FOREIGN KEY (funcionario_id) REFERENCES funcionario(id)" +
            ");",
            "CREATE TABLE IF NOT EXISTS reserva (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  leitor_id INTEGER NOT NULL," +
            "  obra_id INTEGER NOT NULL," +
            "  data_reserva TEXT NOT NULL," +
            "  ativa INTEGER DEFAULT 1," +
            "  FOREIGN KEY (leitor_id) REFERENCES leitor(id)," +
            "  FOREIGN KEY (obra_id) REFERENCES obra(id)" +
            ");"
        };

        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement()) {
            
            for (String sql : sqls) {
                stmt.execute(sql);
            }
            System.out.println("Banco de dados e tabelas criados/verificados com sucesso!");
            
        } catch (Exception e) {
            System.err.println("Erro ao criar tabelas: " + e.getMessage());
        }
    }
}