package com.github.partmeai.examples.sql;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookQueryTest {
    @Test
    @DisplayName("只接受书目库上的单条查询，支持聚合和关联")
    void validate() {
        String sql = "SELECT a.lastName, count(*) FROM Authors a JOIN Books b ON a.id=b.author_ref GROUP BY a.lastName";
        assertEquals(sql, BookQuery.check(sql));
        assertThrows(IllegalArgumentException.class, () -> BookQuery.check("delete from Books"));
        assertThrows(IllegalArgumentException.class, () -> BookQuery.check("select * from other_table"));
        assertThrows(IllegalArgumentException.class, () -> BookQuery.check("select * from Books; select * from Authors"));
        assertThrows(IllegalArgumentException.class, () -> BookQuery.check("select title into copies from Books"));
        assertThrows(IllegalArgumentException.class, () -> BookQuery.check("select * from Books for update"));
        assertThrows(IllegalArgumentException.class, () -> BookQuery.check("not a query"));
    }
}
