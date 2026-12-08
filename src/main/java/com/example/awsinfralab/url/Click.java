package com.example.awsinfralab;

import java.util.Objects;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class Click {

    private final long id;
    private final long entryId;
    private final Instant clickedAt;

    public Click(long id, long entryId, Instant clickedAt) {
        this.id = id;
        this.entryId = entryId;
        this.clickedAt = clickedAt;
    }

    public long getId() {
        return id;
    }

    @JsonProperty("entry_id")
    public long getEntryId() {
        return entryId;
    }

    @JsonProperty("clicked_at")
    public Instant getClickedAt() {
        return clickedAt;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Click click)) {
            return false;
        }
        return id == click.id
                && Objects.equals(entryId, click.entryId)
                && Objects.equals(clickedAt, click.clickedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, entryId, clickedAt);
    }

    @Override
    public String toString() {
        return "Click[id=" + id + ", entry_id=" + entryId + ", clicked_at=" + clickedAt + "]";
    }
}
