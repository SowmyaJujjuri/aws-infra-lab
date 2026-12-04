package com.example.awsinfralab;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.core.ObjectReadContext.Base;

@RestController 
public class UrlController {

    private final Map<Long, Entry> entries = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();
    private static final String template = "https://sj-test%s.com";

    @GetMapping
    public List<Entry> getAll() {
        return List.copyOf(entries.values());
    }

    @PostMapping
    public ResponseEntity<Entry> create(@RequestBody CreateEntryRequest entryRequest){
        long id = counter.getAndIncrement();
        String short_url = template.formatted(Base62.encode(id));
        Entry entry = new Entry(id, entryRequest.long_url(), short_url);
        entries.put(id, entry);

        return ResponseEntity.status(HttpStatus.CREATED).body(entry);
    }

}
