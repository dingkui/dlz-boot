package com.dlz.boot.app.sys.ge.code.support;

import org.junit.jupiter.api.Test;

import java.sql.DriverManager;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcSchemaReaderTest {
    @Test
    void matchesLiteralUnderscoresAndKeepsTheInputKey() throws SQLException {
        try (var db = DriverManager.getConnection("jdbc:sqlite::memory:"); var sql = db.createStatement()) {
            sql.execute("CREATE TABLE crm_order (order_no TEXT PRIMARY KEY, created_at DATETIME NOT NULL, memo TEXT)");
            sql.execute("CREATE TABLE crmxorder (other_id INTEGER PRIMARY KEY, unrelated TEXT)");
            sql.execute("CREATE TABLE crm_archive (old_no TEXT PRIMARY KEY)");
            var tables = JdbcSchemaReader.read(db, new String[]{"CRM_"},
                    new String[]{"CRM_ORDER", "crm_archive"}, new String[]{"CRM_ARCHIVE"});
            assertThat(tables).hasSize(1);
            var table = tables.get(0);
            assertThat(table.getName()).isEqualTo("crm_order");
            assertThat(table.getEntityName()).isEqualTo("Order");
            assertThat(table.getColumns()).extracting(GeneratorTable.Column::getPropertyName)
                    .containsExactly("orderNo", "createdAt", "memo");
            var primary = table.getPrimaryKey();
            assertThat(primary.getName()).isEqualTo("order_no");
            assertThat(primary.getJavaType()).isEqualTo("java.lang.String");
            assertThat(primary.isAutoIncrement()).isFalse();
            assertThat(primary.isNullable()).isFalse();
            assertThat(table.getColumns().get(1).getJavaType()).isEqualTo("java.time.LocalDateTime");
            assertThat(table.getColumns().get(1).isNullable()).isFalse();
            assertThat(table.getColumns().get(2).isNullable()).isTrue();
        }
    }

    @Test
    void distinguishesSqliteRowIdFromAnExplicitIntegerKey() throws SQLException {
        try (var db = DriverManager.getConnection("jdbc:sqlite::memory:"); var sql = db.createStatement()) {
            sql.execute("CREATE TABLE generated_key (task_no INTEGER PRIMARY KEY)");
            sql.execute("CREATE TABLE assigned_key (task_no INTEGER PRIMARY KEY) WITHOUT ROWID");
            var generated = JdbcSchemaReader.read(db, null, new String[]{"generated_key"}, null).get(0);
            assertThat(generated.getPrimaryKey().isAutoIncrement()).isTrue();
            assertThat(generated.getPrimaryKey().getJavaType()).isEqualTo("java.lang.Long");
            var assigned = JdbcSchemaReader.read(db, null, new String[]{"assigned_key"}, null).get(0);
            assertThat(assigned.getPrimaryKey().isAutoIncrement()).isFalse();
        }
    }

    @Test
    void rejectsMissingAndCompositeKeysBeforeGeneratingCrud() throws SQLException {
        try (var db = DriverManager.getConnection("jdbc:sqlite::memory:"); var sql = db.createStatement()) {
            sql.execute("CREATE TABLE no_key (name TEXT)");
            sql.execute("CREATE TABLE role_user (role_id INTEGER, user_id INTEGER, PRIMARY KEY (role_id, user_id))");
            for (String name : new String[]{"no_key", "role_user"}) {
                assertThatThrownBy(() -> JdbcSchemaReader.read(db, null, new String[]{name}, null))
                        .isInstanceOf(IllegalArgumentException.class).hasMessageContaining(name).hasMessageContaining("主键");
            }
        }
    }
}
