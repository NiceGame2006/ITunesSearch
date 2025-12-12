package com.itunes.search.service;

import com.itunes.search.model.ItunesApiResponse;
import com.itunes.search.model.Song;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItunesService {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String defaultArtist;
    private final int defaultLimit;
    private final String defaultMedia;

    public ItunesService(
            RestTemplate restTemplate,
            @Value("${itunes.api.base-url}") String baseUrl,
            @Value("${itunes.api.default-artist}") String defaultArtist,
            @Value("${itunes.api.default-limit}") int defaultLimit,
            @Value("${itunes.api.default-media}") String defaultMedia) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.defaultArtist = defaultArtist;
        this.defaultLimit = defaultLimit;
        this.defaultMedia = defaultMedia;
    }

    @Cacheable(value = "songs", key = "'default'")
    public List<Song> fetchSongsFromItunes() {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/search")
                .queryParam("term", defaultArtist)
                .queryParam("limit", defaultLimit)
                .queryParam("media", defaultMedia)
                .toUriString();

        try {
            ItunesApiResponse response = restTemplate.getForObject(url, ItunesApiResponse.class);
            
            if (response != null && response.getResults() != null) {
                List<Song> songs = response.getResults().stream()
                        .filter(song -> song.getTrackName() != null && !song.getTrackName().isEmpty())
                        .collect(Collectors.toList());
                
                return songs;
            }
            
            return new ArrayList<>();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch songs from iTunes API", e);
        }
    }

    public List<Song> searchSongs(List<Song> songs, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return songs;
        }

        String searchTerm = keyword.toLowerCase().trim();
        return songs.stream()
                .filter(song -> {
                    String trackName = song.getTrackName() != null ? song.getTrackName().toLowerCase() : "";
                    String albumName = song.getCollectionName() != null ? song.getCollectionName().toLowerCase() : "";
                    return trackName.contains(searchTerm) || albumName.contains(searchTerm);
                })
                .collect(Collectors.toList());
    }

    public List<Song> sortSongs(List<Song> songs, String sortBy) {
        if (songs == null || songs.isEmpty()) {
            return songs;
        }

        Comparator<Song> comparator;
        
        if ("album".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(
                    song -> song.getCollectionName() != null ? song.getCollectionName().toLowerCase() : "",
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
        } else {
            comparator = Comparator.comparing(
                    song -> song.getTrackName() != null ? song.getTrackName().toLowerCase() : "",
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
        }

        return songs.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
}
