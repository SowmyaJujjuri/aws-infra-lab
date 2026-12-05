package com.example.awsinfralab;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController 
public class UrlController {

    // private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    // private final AtomicLong counter = new AtomicLong();
    // private static final String template = "https://sj-test%s.com";
    private final EntryRepository entryRepository;

    public UrlController(EntryRepository entryRepository) {
        this.entryRepository = entryRepository;
    }

    @GetMapping
    public List<Entry> getAll() {
        return entryRepository.findAll();
    }

    @PostMapping("/entry")
    public ResponseEntity<Entry> create(@RequestBody CreateEntryRequest request){
        Entry entry = entryRepository.create(request.long_url());
        return ResponseEntity.status(HttpStatus.CREATED).body(entry);
    }

    @GetMapping("/entry")
    public ResponseEntity<String> getEntry(@RequestParam String shortUrl) {
        return entryRepository.findByShortUrl(shortUrl)
        .map(entry -> ResponseEntity.ok(entry.getLongUrl()))
        .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/entry")
    public ResponseEntity<Void> deleteEntry(@RequestParam String shortUrl) {
        int deleted = entryRepository.delete(shortUrl);

        HttpStatus status = deleted > 0 ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status).build();
    }

}
