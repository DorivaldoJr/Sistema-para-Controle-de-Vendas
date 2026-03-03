package com.pointtech; // Verifique se o nome do pacote bate com a pasta

import com.pointtech.database.ConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;

public class TesteConexao {
    public static void main(String[] args) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            if (conn != null) {
                System.out.println(" Conexão estabelecida com sucesso!");
            }
        } catch (SQLException e) {
            System.err.println(" Falha na conexão!");
            e.printStackTrace();
        }
    }
}