package com.example.awsinfralab;

import org.springframework.stereotype.Repository;
import org.apache.logging.log4j.message.EntryMessage;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;
import java.util.Optional;

@Repository 
public class EntryRepository {
    
    private final JdbcClient jdbc;
    private static final String template = "https://sj-test%s.com";

    public EntryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Entry> findByShortUrl(String shortUrl) {
        return jdbc.sql("""
            SELECT id, long_url, short_url
            FROM entries
            WHERE short_url = :shortUrl
            """)
            .param("shortUrl", shortUrl)
            .query((row, rowNum) -> new Entry(
                    row.getLong("id"),
                    row.getString("long_url"),
                    row.getString("short_url")))
            .optional();
    }

    public int delete(String shortUrl) {
        return jdbc.sql("""
            DELETE FROM entries
            WHERE short_url = :shortUrl
            """)
            .param("shortUrl", shortUrl)
            .update();
    }

    public Entry create(String longUrl) {
        Long id = jdbc.sql("""
            SELECT nextval('entry_id_seq')
            """)
            .query(Long.class)
            .single();

        String shortUrl = template.formatted(Base62.encode(id));

        jdbc.sql("""
            INSERT INTO entries (id, long_url, short_url)
            VALUES (:id, :longUrl, :shortUrl)
            """)
            .param("id", id)
            .param("longUrl", longUrl)
            .param("shortUrl", shortUrl)
            .update();

        return new Entry(id, longUrl, shortUrl);
    }

    public List<Entry> findAll() {
        return jdbc.sql("""
            SELECT id, long_url, short_url
            FROM entries
            ORDER by id
            """)
            .query((row, rowNum) -> new Entry(
                    row.getLong("id"),
                    row.getString("long_url"),
                    row.getString("short_url")))
            .list();
    }
}
