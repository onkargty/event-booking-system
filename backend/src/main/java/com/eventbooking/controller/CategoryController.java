package com.eventbooking.controller;

import com.eventbooking.entity.EventCategory;
import com.eventbooking.repository.EventCategoryRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final EventCategoryRepository categories;
    public CategoryController(EventCategoryRepository categories) { this.categories = categories; }
    @GetMapping public List<EventCategory> list() { return categories.findAll(); }
}
