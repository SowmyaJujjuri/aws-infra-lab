package com.example.awsinfralab;

import java.util.List;
import java.util.Map;
import java.net.URI;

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

    private final EntryRepository entryRepository;
    private final ClickRepository clickRepository;

    public UrlController(EntryRepository entryRepository, ClickRepository clickRepository) {
        this.entryRepository = entryRepository;
        this.clickRepository = clickRepository;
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
    public ResponseEntity<Void> getEntry(@RequestParam String shortUrl) {
        return entryRepository.findByShortUrl(shortUrl)
                .map(entry -> {
                    URI destination = URI.create(entry.getLongUrl());
                    clickRepository.recordClick(entry.getId());

                    return ResponseEntity.status(HttpStatus.FOUND)
                        .location(destination)
                        .<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/entry")
    public ResponseEntity<Void> deleteEntry(@RequestParam String shortUrl) {
        long deleted = entryRepository.delete(shortUrl);

        HttpStatus status = deleted > 0 ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status).build();
    }

    @GetMapping("/entry/clicks")
    public ResponseEntity<Long> getClickCount(@RequestParam String shortUrl) {
        return entryRepository.findByShortUrl(shortUrl)
            .map(entry -> {
                long count = clickRepository.countByEntryId(entry.getId());
                return ResponseEntity.ok(count);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
