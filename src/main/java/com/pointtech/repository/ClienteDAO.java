package com.pointtech.repository;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDateTime;
import com.pointtech.model.Cliente;
import com.pointtech.database.ConnectionFactory;
import com.pointtech.database.JsonUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public void salvar(Cliente cliente) {
        // 1. Defesa contra nulos e espaços em branco
        if (cliente.getTipo() == null || cliente.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("O tipo de cliente é obrigatório!");
        }

        // 2. Padronização e Validação do Tipo
        String t = cliente.getTipo().toUpperCase().trim();
        if (!t.equals("ATACADO") && !t.equals("VAREJO") && !t.equals("AMBOS")) {
            throw new IllegalArgumentException("Tipo de cliente inválido! Escolha ATACADO, VAREJO ou AMBOS.");
        }

        String sql = "INSERT INTO cliente (nome, email, contato, cpf_cnpj, tipo, endereco) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getContato());
            stmt.setString(4, cliente.getCpfCnpj());
            stmt.setString(5, t); // O tipo formatado e validado entra aqui
            stmt.setString(6, cliente.getEndereco());

            stmt.executeUpdate();
            System.out.println(" Cliente cadastrado com sucesso!");

        } catch (SQLException e) {
            // Esta exceção é útil para avisar que a Unique Constraint do CPF falhou
            throw new RuntimeException("Erro ao salvar cliente. O CPF/CNPJ já está cadastrado?", e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setNome(rs.getString("nome"));
        c.setEmail(rs.getString("email"));
        c.setContato(rs.getString("contato"));
        c.setCpfCnpj(rs.getString("cpf_cnpj"));
        c.setTipo(rs.getString("tipo"));
        c.setEndereco(rs.getString("endereco"));

        // Leitura do Timestamp para LocalDateTime do Java 8+
        if (rs.getTimestamp("data_cadastro") != null) {
            c.setDataCadastro(rs.getTimestamp("data_cadastro").toLocalDateTime());
        }

        return c;
    }

    // Retorna um único cliente ou "null" se não encontrar
    public Cliente buscarPorCpfCnpj(String documento) {
        String sql = "SELECT * FROM cliente WHERE cpf_cnpj = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Limpar pontuação caso a tela não tenha limpado
            stmt.setString(1, documento.replaceAll("[^0-9]", ""));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapearCliente(rs);
            }
        } catch (SQLException e) { throw new RuntimeException("Erro ao buscar CPF/CNPJ", e); }
        return null;
    }

    public List<Cliente> buscarPorNome(String pedacoDoNome) {
        List<Cliente> lista = new ArrayList<>();
        // ILIKE faz a busca ignorando maiúsculas e minúsculas no PostgreSQL
        String sql = "SELECT * FROM cliente WHERE nome ILIKE ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + pedacoDoNome + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return lista;
    }

    public List<Cliente> listarPorTipo(String tipo) {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente WHERE tipo = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipo.toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return lista;
    }

    public void imprimirResumoFinanceiro(int clienteId) {
        // Repara na força do SQL com COUNT, SUM e MAX (para pegar a data mais recente)
        String sql = "SELECT COUNT(id) as total_compras, " +
                "SUM(valor_final) as total_gasto, " +
                "AVG(valor_final) as ticket_medio, " +
                "MAX(data_venda) as ultima_compra " +
                "FROM venda WHERE cliente_id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt("total_compras") > 0) {
                    System.out.println("--- Resumo do Cliente ID " + clienteId + " ---");
                    System.out.println("Compras: " + rs.getInt("total_compras"));
                    System.out.println("Total: R$ " + rs.getBigDecimal("total_gasto"));
                    System.out.println("Ticket Médio: R$ " + rs.getBigDecimal("ticket_medio"));
                    System.out.println("Última Visita: " + rs.getTimestamp("ultima_compra"));
                } else {
                    System.out.println("Cliente ainda não realizou compras.");
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void atualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nome = ?, email = ?, contato = ?, tipo = ?, endereco = ? WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getContato());
            stmt.setString(4, cliente.getTipo().toUpperCase());
            stmt.setString(5, cliente.getEndereco());
            stmt.setInt(6, cliente.getId());

            int afetados = stmt.executeUpdate();
            if (afetados == 0) throw new RuntimeException("Cliente não encontrado para edição.");

        } catch (SQLException e) { throw new RuntimeException("Erro ao atualizar", e); }
    }
}
