package com.example.history;
import com.fasterxml.jackson.annotation.JsonProperty;
record Article(String title, @JsonProperty("story_title") String storyTitle) {}