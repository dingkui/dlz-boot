package com.dlz.develop;

import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TableInfoExampleApplication  {
    public static void main(String[] args) {
        run();
    }

    public static void run(){
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl("jdbc:mysql://192.168.1.126:3306/elec?useSSL=false&useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&transformedBitIsBoolean=true&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true");
        dataSource.setUsername("root");
        dataSource.setPassword("1234qwer");

        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            String catalog = null; // 如果需要指定 catalog，可以设置为具体的 catalog 名称
            String schemaPattern = null; // 如果需要指定 schema，可以设置为具体的 schema 名称
            String tableNamePattern = "SYS_%"; // 使用 "%" 表示匹配所有表
            String[] types = {"TABLE"};

            try (ResultSet tables = metaData.getTables(catalog, schemaPattern, tableNamePattern, types)) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    System.out.println("Table Name: " + tableName);

                    try (ResultSet columns = metaData.getColumns(catalog, schemaPattern, tableName, "%")) {
                        while (columns.next()) {
                            String columnName = columns.getString("COLUMN_NAME");
                            String columnType = columns.getString("TYPE_NAME");
                            int columnSize = columns.getInt("COLUMN_SIZE");
                            int decimalDigits = columns.getInt("DECIMAL_DIGITS");
                            String isNullable = columns.getString("IS_NULLABLE");
                            String columnDef = columns.getString("COLUMN_DEF");
                            int ordinalPosition = columns.getInt("ORDINAL_POSITION");

                            System.out.println("Column Name: " + columnName);
                            System.out.println("Column Type: " + columnType);
                            System.out.println("Column Size: " + columnSize);
                            System.out.println("Decimal Digits: " + decimalDigits);
                            System.out.println("Is Nullable: " + isNullable);
                            System.out.println("Column Default: " + columnDef);
                            System.out.println("Ordinal Position: " + ordinalPosition);
                            System.out.println("-----------------------------");
                        }
                    }
                    System.out.println("=================================");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
