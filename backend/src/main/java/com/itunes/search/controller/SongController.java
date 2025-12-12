package com.itunes.search.controller;

import com.itunes.search.model.Song;
import com.itunes.search.service.ItunesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final ItunesService itunesService;

    public SongController(ItunesService itunesService) {
        this.itunesService = itunesService;
    }

    @GetMapping
    public ResponseEntity<List<Song>> getSongs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "song") String sortBy) {
        
        try {
            List<Song> songs = itunesService.fetchSongsFromItunes();
            
            songs = itunesService.searchSongs(songs, keyword);
            
            songs = itunesService.sortSongs(songs, sortBy);
            
            return ResponseEntity.ok(songs);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
