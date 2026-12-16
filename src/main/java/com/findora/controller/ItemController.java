package com.findora.controller;

import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.ItemType;
import com.findora.dto.ImageUploadResponse;
import com.findora.dto.ItemRequest;
import com.findora.dto.ItemResponse;
import com.findora.dto.MatchResponse;
import com.findora.exception.ApiException;
import com.findora.service.ImageStorageService;
import com.findora.service.ItemService;
import com.findora.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final MatchingService matchingService;
    private final ImageStorageService imageStorageService;

    public ItemController(ItemService itemService,
                          MatchingService matchingService,
                          ImageStorageService imageStorageService) {
        this.itemService = itemService;
        this.matchingService = matchingService;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public List<ItemResponse> search(@RequestParam(name = "q", required = false) String q,
                                     @RequestParam(name = "type", required = false) ItemType type,
                                     @RequestParam(name = "status", required = false) ItemStatus status,
                                     @RequestParam(name = "categoryId", required = false) Long categoryId,
                                     @RequestParam(name = "location", required = false) String location) {
        return itemService.search(q, type, status, categoryId, location);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse report(@Valid @RequestBody ItemRequest request, Authentication authentication) {
        return itemService.report(authentication.getName(), request);
    }

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageUploadResponse uploadImage(@RequestParam("file") MultipartFile file,
                                           Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw ApiException.unauthorized("Authentication required");
        }
        return new ImageUploadResponse(imageStorageService.store(file));
    }

    @GetMapping("/mine")
    public List<ItemResponse> mine(Authentication authentication) {
        return itemService.byReporter(authentication.getName());
    }

    @GetMapping("/{id}")
    public ItemResponse get(@PathVariable("id") Long id) {
        return itemService.get(id);
    }

    @GetMapping("/{id}/matches")
    public List<MatchResponse> matches(@PathVariable("id") Long id) {
        return matchingService.matchesFor(id);
    }
}
