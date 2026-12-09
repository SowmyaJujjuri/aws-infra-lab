package com.example.awsinfralab;

import org.springframework.stereotype.Repository;
import org.apache.logging.log4j.message.EntryMessage;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;
import java.util.Optional;
import java.time.Instant;
import java.util.UUID;
import java.time.OffsetDateTime;

@Repository 
public class ClickRepository {
    
    private final JdbcClient jdbc;

    public ClickRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Click recordClick(long entryId) {
        return jdbc.sql("""
            INSERT INTO clicks (entry_id)
            VALUES (:entryId)
            RETURNING id, entry_id, clicked_at
            """)
            .param("entryId", entryId)
            .query((row, rowNum) -> new Click(
                    row.getLong("id"),
                    row.getLong("entry_id"),
                    row.getObject("clicked_at", OffsetDateTime.class).toInstant()))
            .single();
    }

    
    public long countByEntryId(long entryId) {
        return jdbc.sql("""
                SELECT COUNT(*)
                FROM clicks
                WHERE entry_id = :entryId
                """)
                .param("entryId", entryId)
                .query(Long.class)
                .single();
    }
}
