package com.example.awsinfralab;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class Entry {

    private final long id;
    private final String longUrl;
    private final String shortUrl;

    public Entry(long id, String longUrl, String shortUrl) {
        this.id = id;
        this.longUrl = longUrl;
        this.shortUrl = shortUrl;
    }

    public long getId() {
        return id;
    }

    @JsonProperty("long_url")
    public String getLongUrl() {
        return longUrl;
    }

    @JsonProperty("short_url")
    public String getShortUrl() {
        return shortUrl;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Entry entry)) {
            return false;
        }
        return id == entry.id
                && Objects.equals(longUrl, entry.longUrl)
                && Objects.equals(shortUrl, entry.shortUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, longUrl, shortUrl);
    }

    @Override
    public String toString() {
        return "Entry[id=" + id + ", long_url=" + longUrl + ", short_url=" + shortUrl + "]";
    }
}
