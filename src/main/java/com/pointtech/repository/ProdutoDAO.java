package com.pointtech.repository;

import com.pointtech.database.ConnectionFactory;
import com.pointtech.database.JsonUtil;
import com.pointtech.model.Produto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;


public class ProdutoDAO {

    public void salvar(Produto produto) {
        String sql = "INSERT INTO produto (nome, categoria, preco_custo, valor_final, atributos_variados) VALUES (?, ?, ?, ?, ?::jsonb)";
        // ::jsonb avisa ao banco que deve converter a string para fomrato binario  JSON

        try (Connection conn = ConnectionFactory.getConnection(); // Conexào com o BD
             PreparedStatement stmt = conn.prepareStatement(sql)) { // prepareStatement serve para o banco receber a string (?, ?, ...) e preparar os dados para nao dar erro.

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getCategoria());
            stmt.setBigDecimal(3, produto.getPrecoCusto());
            stmt.setBigDecimal(4, produto.getValorFinal());

            // transforma o objeto em String
            String jsonString = produto.getAtributosVariados() != null ? produto.getAtributosVariados().toString() : "{}";
            stmt.setString(5, jsonString);

            stmt.executeUpdate();
            System.out.println(" Produto salvo com sucesso!");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar produto", e);
        }
    }

    public List<Produto> listarTodos() {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT * FROM produto";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) { // ResultSet é o cursor do banco

            while (rs.next()) {
                Produto p = new Produto();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setValorFinal(rs.getBigDecimal("valor_final"));

                // Aqui usamos o JsonUtil (Jackson) para ler o JSONB de volta para o Java
                String jsonRaw = rs.getString("atributos_variados");
                p.setAtributosVariados(JsonUtil.stringToJson(jsonRaw));

                produtos.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar produtos", e);
        }
        return produtos;
    }


    public Produto buscarPorId(int id) {
        String sql = "SELECT * FROM produto WHERE id = ? AND ativo = true";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id); // Preenche o primeiro '?' com o id

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearProduto(rs); // Função auxiliar que criaremos abaixo
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar por ID", e);
        }
        return null;
    }


    public List<Produto> buscarPorNome(String nomeBusca) {
        List<Produto> lista = new ArrayList<>();
        // ILIKE ignora maiúsculas/minúsculas no Postgres. % é o coringa.
        String sql = "SELECT * FROM produto WHERE nome ILIKE ? AND ativo = true";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // O % faz buscar qualquer coisa antes ou depois do nome
            stmt.setString(1, "%" + nomeBusca + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProduto(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar por nome", e);
        }
        return lista;
    }

    public void desativar(int id) {
        String sql = "UPDATE produto SET ativo = false WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println(" Produto desativado (ele ainda existe no banco, mas sumiu das telas).");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao desativar produto", e);
        }
    }



    public List<Produto> listarEstoqueBaixo() {
        List<Produto> lista = new ArrayList<>();
        // Comparamos duas colunas diretamente no SQL: estoque_atual <= estoque_minimo
        String sql = "SELECT * FROM produto WHERE estoque_atual <= estoque_minimo AND ativo = true";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                lista.add(mapearProduto(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao gerar relatório de estoque baixo", e);
        }
        return lista;
    }

    public void reajustarPrecosPorCategoria(String categoria, double percentual) {
        // Exemplo: valor_final * 1.10 (aumenta 10%)
        String sql = "UPDATE produto SET valor_final = valor_final * ? WHERE categoria = ? AND ativo = true";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // O SQL continua o mesmo, mudamos apenas a injeção do valor:
            BigDecimal fator = BigDecimal.ONE.add(BigDecimal.valueOf(percentual).divide(BigDecimal.valueOf(100)));
            stmt.setBigDecimal(1, fator);

            stmt.setDouble(1, fator);
            stmt.setString(2, categoria);

            int totalAlterados = stmt.executeUpdate();
            System.out.println(" Reajuste concluído! " + totalAlterados + " produtos atualizados.");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao realizar reajuste em massa", e);
        }
    }

    public void abaterEstoque(int id, int quantidadeVendida) {
        String sql = "UPDATE produto SET estoque_atual = estoque_atual - ? WHERE id = ? AND estoque_atual >= ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantidadeVendida);
            stmt.setInt(2, id);
            stmt.setInt(3, quantidadeVendida); // Garante que não vende o que não tem

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                throw new RuntimeException("Estoque insuficiente ou produto não encontrado.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao abater estoque", e);
        }
    }

    private Produto mapearProduto(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setCategoria(rs.getString("categoria"));
        p.setValorFinal(rs.getBigDecimal("valor_final"));
        p.setEstoqueAtual(rs.getInt("estoque_atual"));
        p.setEstoqueMinimo(rs.getInt("estoque_minimo"));
        p.setAtivo(rs.getBoolean("ativo"));

        // Jackson lendo o JSONB
        String jsonRaw = rs.getString("atributos_variados");
        p.setAtributosVariados(JsonUtil.stringToJson(jsonRaw));

        return p;
    }
}