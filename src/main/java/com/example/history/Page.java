package com.example.history;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

record Page<T>(Integer page, @JsonProperty("total_pages") Integer totalPages, List<T> data) {}