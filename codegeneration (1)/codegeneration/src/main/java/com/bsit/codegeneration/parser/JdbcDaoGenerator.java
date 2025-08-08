package com.bsit.codegeneration.parser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

import com.bsit.codegeneration.model.DatabaseConfig;
import com.bsit.codegeneration.model.TargetConfig;

public class JdbcDaoGenerator {

    public static void generateDao(String tableName, DatabaseMetaData metaData, DatabaseConfig dbConfig, TargetConfig target) throws Exception {
        // Derive class names and package
        String rawClassName = stripPrefix(tableName, dbConfig.getNamingStrategy().getStripPrefixes());
        String className = toCamelCase(rawClassName, dbConfig.getNamingStrategy().getUppercaseAcronyms(), true);
        String recordClassName = className;
        String daoClassName = className + "JdbcDao";
        String packageName = target.getBasePackage() + "." + target.getDaoPackage();

        // Get all columns
        ResultSet columns = metaData.getColumns(null, null, tableName, null);
        List<String> fieldNames = new ArrayList<>();
        List<String> fieldTypes = new ArrayList<>();
        while (columns.next()) {
            String colName = columns.getString("COLUMN_NAME");
            String javaType = mapDbTypeToJava(columns.getString("TYPE_NAME"));
            fieldNames.add(colName);
            fieldTypes.add(javaType);
        }
        columns.close();

        // Get primary keys
        Set<String> pkFields = new LinkedHashSet<>();
        ResultSet pkRs = metaData.getPrimaryKeys(null, null, tableName);
        while (pkRs.next()) {
            pkFields.add(pkRs.getString("COLUMN_NAME"));
        }
        pkRs.close();

        // If no PK, just pick first column
        if (pkFields.isEmpty() && !fieldNames.isEmpty()) {
            pkFields.add(fieldNames.get(0));
        }

        // Build class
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
          .append("                list.add(mapRow(rs));\n")
          .append("            }\n")
          .append("        }\n")
          .append("        return list;\n")
          .append("    }\n\n");

        // findById() only if single PK
        if (pkFields.size() == 1) {
            String pkField = pkFields.iterator().next();
            String idType = fieldTypes.get(fieldNames.indexOf(pkField));

            sb.append("    public ").append(recordClassName).append(" findById(").append(idType).append(" id) throws SQLException {\n")
              .append("        String sql = \"SELECT * FROM ").append(tableName).append(" WHERE ").append(pkField).append(" = ?\";\n")
              .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n")
              .append("            ps.setObject(1, id);\n")
              .append("            try (ResultSet rs = ps.executeQuery()) {\n")
              .append("                if (rs.next()) {\n")
              .append("                    return mapRow(rs);\n")
              .append("                }\n")
              .append("            }\n")
              .append("        }\n")
              .append("        return null;\n")
              .append("    }\n\n");
        }

        // insert()
        sb.append("    public int insert(").append(recordClassName).append(" entity) throws SQLException {\n")
          .append("        String sql = \"INSERT INTO ").append(tableName).append(" (")
          .append(String.join(", ", fieldNames)).append(") VALUES (")
          .append(fieldNames.stream().map(f -> "?").collect(Collectors.joining(", "))).append(")\";\n")
          .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n");

        for (int i = 0; i < fieldNames.size(); i++) {
            sb.append("            ps.setObject(").append(i + 1).append(", entity.get")
              .append(toCamelCase(fieldNames.get(i), List.of(), true)).append("());\n");
        }
        sb.append("            return ps.executeUpdate();\n")
          .append("        }\n")
          .append("    }\n\n");

        // update() only if PK exists
        if (!pkFields.isEmpty()) {
            sb.append("    public int update(").append(recordClassName).append(" entity) throws SQLException {\n")
              .append("        String sql = \"UPDATE ").append(tableName).append(" SET ")
              .append(fieldNames.stream().map(f -> f + " = ?").collect(Collectors.joining(", ")))
              .append(" WHERE ")
              .append(pkFields.stream().map(pk -> pk + " = ?").collect(Collectors.joining(" AND "))).append("\";\n")
              .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n");

            int paramIndex = 1;
            for (String field : fieldNames) {
                sb.append("            ps.setObject(").append(paramIndex++).append(", entity.get")
                  .append(toCamelCase(field, List.of(), true)).append("());\n");
            }
            for (String pk : pkFields) {
                sb.append("            ps.setObject(").append(paramIndex++).append(", entity.get")
                  .append(toCamelCase(pk, List.of(), true)).append("());\n");
            }
            sb.append("            return ps.executeUpdate();\n")
              .append("        }\n")
              .append("    }\n\n");
        }

        // delete() only if PK exists
        if (!pkFields.isEmpty()) {
            if (pkFields.size() == 1) {
                String pkField = pkFields.iterator().next();
                String idType = fieldTypes.get(fieldNames.indexOf(pkField));
                sb.append("    public int delete(").append(idType).append(" id) throws SQLException {\n")
                  .append("        String sql = \"DELETE FROM ").append(tableName).append(" WHERE ").append(pkField).append(" = ?\";\n")
                  .append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {\n")
                  .append("            ps.setObject(1, id);\n")
                  .append("            return ps.executeUpdate();\n")
                  .append("        }\n")
                  .append("    }\n\n");
            }
        }

        // mapRow() method
        sb.append("    private ").append(recordClassName).append(" mapRow(ResultSet rs) throws SQLException {\n")
          .append("        return new ").append(recordClassName).append("(");
        for (int i = 0; i < fieldNames.size(); i++) {
            sb.append("rs.getObject(\"").append(fieldNames.get(i)).append("\")");
            if (i < fieldNames.size() - 1) sb.append(", ");
        }
        sb.append(");\n")
          .append("    }\n");

        sb.append("}\n");

        // Write file
        Path outputPath = Paths.get(target.getOutputDirectory(), packageName.replace(".", "/"), daoClassName + ".java");
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, sb.toString());
    }

    private static String stripPrefix(String name, List<String> prefixes) {
        for (String prefix : prefixes) {
            if (name.startsWith(prefix)) return name.substring(prefix.length());
        }
        return name;
    }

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

    private static String mapDbTypeToJava(String dbType) {
        dbType = dbType == null ? "" : dbType.toUpperCase();
        return switch (dbType) {
            case "VARCHAR", "CHAR", "TEXT", "LONGTEXT", "CLOB" -> "String";
            case "INT", "INTEGER", "SMALLINT" -> "Integer";
            case "BIGINT" -> "Long";
            case "DECIMAL", "NUMERIC" -> "java.math.BigDecimal";
            case "FLOAT", "REAL", "DOUBLE", "DOUBLE PRECISION" -> "Double";
            case "BOOLEAN", "BIT" -> "Boolean";
            case "DATE" -> "java.sql.Date";
            case "TIME" -> "java.sql.Time";
            case "DATETIME", "TIMESTAMP" -> "java.sql.Timestamp";
            case "BLOB", "BINARY", "VARBINARY", "LONGBLOB" -> "byte[]";
            default -> "Object";
        };
    }
}
