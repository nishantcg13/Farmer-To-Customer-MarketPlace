package com.cdac.category.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cdac.category.entity.Category;
import com.cdac.category.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get category by ID
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // Add new category
    public Category addCategory(Category category) {
        return categoryRepository.save(category);
    }

    // Update existing category
    public Optional<Category> updateCategory(Long id, Category updatedCategory) {

        return categoryRepository.findById(id).map(existingCategory -> {

            existingCategory.setName(updatedCategory.getName());
            existingCategory.setDescription(updatedCategory.getDescription());
            existingCategory.setActive(updatedCategory.getActive());

            return categoryRepository.save(existingCategory);
        });
    }

    // Delete category
    public boolean deleteCategory(Long id) {

        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            return true;
        }

        return false;
    }
}