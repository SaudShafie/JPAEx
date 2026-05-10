package org.example.jpaex.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jpaex.ApiResponse.ApiResponse;
import org.example.jpaex.Model.Category;
import org.example.jpaex.Service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/categories")

public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("/get-categories")
    public ResponseEntity<?> getCategories() {
        ArrayList<Category> categories = (ArrayList<Category>) categoryService.getCategories();
        if (categories.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("There is no categories"));
        }
        return ResponseEntity.status(200).body(categories);
    }

    @PostMapping("/add-category")
    public ResponseEntity<?> addCategories(@RequestBody @Valid Category category, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        categoryService.addCategory(category);
            return ResponseEntity.status(200).body(new ApiResponse("New category has been added"));

    }

    @PutMapping("/update-category/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Integer id, @RequestBody @Valid Category category, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        if (categoryService.updateCategory(id, category)) {
            return ResponseEntity.status(200).body(new ApiResponse("category has been updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Category id not found!"));
    }

    @DeleteMapping("/delete-category/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Integer id) {
        if (categoryService.deleteCategory(id)) {
            return ResponseEntity.status(200).body(new ApiResponse("category has been deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("Category id not found!"));
    }}
