package com.itunes.search.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Song {
    
    @JsonProperty("trackName")
    private String trackName;
    
    @JsonProperty("collectionName")
    private String collectionName;
    
    @JsonProperty("artworkUrl100")
    private String artworkUrl100;
    
    @JsonProperty("artistName")
    private String artistName;
}
