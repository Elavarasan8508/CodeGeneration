package com.bsit.codegeneration.generator.jdbc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

import com.bsit.codegeneration.model.DatabaseConfig;
import com.bsit.codegeneration.model.TargetConfig;

public class JdbcDaoGenerator {

    public static void generateDao(String tableName, ResultSet columns, DatabaseConfig dbConfig, TargetConfig target) throws Exception {
        // Derive class names and package
        String rawClassName = stripPrefix(tableName, dbConfig.getNamingStrategy().getStripPrefixes());
        String className = toCamelCase(rawClassName, dbConfig.getNamingStrategy().getUppercaseAcronyms(), true);
        String recordClassName = className;
        String daoClassName = className + "JdbcDao";
        String packageName = target.getBasePackage() + "." + target.getDaoPackage();

        // Collect column info
        List<String> fieldNames = new ArrayList<>();
        List<String> fieldTypes = new ArrayList<>();
        String pkField = null;
        String idType = "Long";

        while (columns.next()) {
            String colName = columns.getString("COLUMN_NAME");
            fieldNames.add(colName);
            fieldTypes.add(mapDbTypeToJava(columns.getString("TYPE_NAME")));

            if (pkField == null && (colName.equalsIgnoreCase("id") || colName.endsWith("_id"))) {
                pkField = colName;
                idType = mapDbTypeToJava(columns.getString("TYPE_NAME"));
            }
        }
        if (pkField == null) pkField = "id";

        // Start generating class code
        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n")
          .append("import java.sql.*;\nimport java.util.*;\n")
          .append("import ").append(target.getBasePackage()).append(".")
          .append(target.getRecordPackage()).append(".").append(recordClassName).append(";\n\n")

          .append("public class ").append(daoClassName).append(" {\n\n")
          .append("    private final Connection conn;\n\n")
          .append("    public ").append(daoClassName).append("(Connection conn) {\n")
          .append("        this.conn = conn;\n    }\n\n");

        // findAll()
        sb.append("    public List<").append(recordClassName).append("> findAll() throws SQLException {\n")
          .append("        String sql = \"SELECT * FROM ").append(tableName).append("\";\n")
          .append("        List<").append(recordClassName).append("> list = new ArrayList<>();\n")
          .append("        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {\n")
          .append("            while (rs.next()) {\n")
          .append("                list.add(new ").append(recordClassName).append("(");

        for (int i = 0; i < fieldNames.size(); i++) {
            sb.append("rs.getObject(\"").append(fieldNames.get(i)).append("\")");
            if (i < fieldNames.size() - 1) sb.append(", ");
        }
        sb.append("));\n            }\n        }\n        return list;\n    }\n\n");

        // findById()
        sb.append("    public ").append(recordClassName).append(" findById(").append(idType).append(" ").append(pkField).append(") throws SQLException {\n")
          .append("        String sql = \"SELECT * FROM ").append(tableName).append(" WHERE ").append(pkField).append(" = ?\";\n")
          .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n")
          .append("            ps.setObject(1, ").append(pkField).append(");\n")
          .append("            try (ResultSet rs = ps.executeQuery()) {\n")
          .append("                if (rs.next()) {\n                    return new ").append(recordClassName).append("(");

        for (int i = 0; i < fieldNames.size(); i++) {
            sb.append("rs.getObject(\"").append(fieldNames.get(i)).append("\")");
            if (i < fieldNames.size() - 1) sb.append(", ");
        }
        sb.append(");\n                }\n            }\n        }\n        return null;\n    }\n\n");

     // insert()
        sb.append("    public int insert(").append(recordClassName).append(" entity) throws SQLException {\n");

        // Filter out the primary key/auto-generated ID column
        List<String> insertFields = new ArrayList<>();
        for (String field : fieldNames) {
            if (!field.equalsIgnoreCase("book_id")) { // change "book_id" if your PK name differs
                insertFields.add(field);
            }
        }

        sb.append("        String sql = \"INSERT INTO ").append(tableName).append(" (")
          .append(String.join(", ", insertFields)).append(") VALUES (")
          .append(insertFields.stream().map(f -> "?").collect(Collectors.joining(", "))).append(")\";\n")
          .append("        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {\n");

        // Bind only non-ID fields
        for (int i = 0; i < insertFields.size(); i++) {
            sb.append("            ps.setObject(").append(i + 1).append(", entity.get")
              .append(toCamelCase(insertFields.get(i), List.of(), true)).append("());\n");
        }

        sb.append("            return ps.executeUpdate();\n")
          .append("        }\n")
          .append("    }\n\n");


        // update()
        sb.append("    public int update(").append(recordClassName).append(" entity) throws SQLException {\n")
          .append("        String sql = \"UPDATE ").append(tableName).append(" SET ")
          .append(fieldNames.stream().map(f -> f + " = ?").collect(Collectors.joining(", ")))
          .append(" WHERE ").append(pkField).append(" = ?\";\n")
          .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n");

        for (int i = 0; i < fieldNames.size(); i++) {
            sb.append("            ps.setObject(").append(i + 1).append(", entity.get")
              .append(toCamelCase(fieldNames.get(i), List.of(), true)).append("());\n");
        }
        sb.append("            ps.setObject(").append(fieldNames.size() + 1).append(", entity.get")
          .append(toCamelCase(pkField, List.of(), true)).append("());\n")
          .append("            return ps.executeUpdate();\n        }\n    }\n\n");

        // delete()
        sb.append("    public int delete(").append(idType).append(" ").append(pkField).append(") throws SQLException {\n")
          .append("        String sql = \"DELETE FROM ").append(tableName).append(" WHERE ").append(pkField).append(" = ?\";\n")
          .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n")
          .append("            ps.setObject(1, ").append(pkField).append(");\n")
          .append("            return ps.executeUpdate();\n        }\n    }\n\n");

        sb.append("}\n");

        // Write to file
        Path outputPath = Paths.get(target.getOutputDirectory(), packageName.replace(".", "/"), daoClassName + ".java");
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, sb.toString());
    }

    // Removes prefix from table name
    private static String stripPrefix(String name, List<String> prefixes) {
        for (String prefix : prefixes) {
            if (name.startsWith(prefix)) return name.substring(prefix.length());
        }
        return name;
    }

    // Converts snake_case to CamelCase
    private static String toCamelCase(String name, List<String> acronyms, boolean capitalizeFirst) {
        String[] parts = name.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (acronyms.contains(part.toUpperCase())) {
                sb.append(part.toUpperCase());
            } else if (i == 0 && !capitalizeFirst) {
                sb.append(part);
            } else {
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return sb.toString();
    }

    // Maps SQL data types to Java types
    private static String mapDbTypeToJava(String dbType) {
        return switch (dbType.toUpperCase()) {
            case "VARCHAR", "CHAR", "TEXT" -> "String";
            case "INT", "INTEGER", "BIGINT", "NUMBER" -> "Long";
            case "DATE", "TIMESTAMP" -> "java.sql.Timestamp";
            default -> "String";
        };
    }
}
