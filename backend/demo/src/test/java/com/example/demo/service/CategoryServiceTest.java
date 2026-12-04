package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.controller.CategoryController;
import com.example.demo.dto.CategoryResponse;
import com.example.demo.model.Category;
import com.example.demo.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;

    private final List<Category> storedCategories = new ArrayList<>();
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository);
        when(categoryRepository.existsByNameIgnoreCase(any())).thenAnswer(invocation -> {
            String name = invocation.getArgument(0);
            return storedCategories.stream().anyMatch(category -> category.getName().equalsIgnoreCase(name));
        });
        Mockito.lenient().when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            ReflectionTestUtils.setField(category, "id", (long) storedCategories.size() + 1);
            storedCategories.add(category);
            return category;
        });
        Mockito.lenient().when(categoryRepository.findAllByActiveTrueOrderByNameAsc()).thenAnswer(invocation -> storedCategories.stream()
                .filter(Category::isActive)
                .sorted(Comparator.comparing(Category::getName))
                .toList());
    }

    @Test
    void createTrimsNameBuildsSlugAndMakesCategoryAvailableToPublicController() {
        CategoryResponse created = categoryService.create("  Mỹ phẩm  ");
        CategoryController publicController = new CategoryController(categoryService);

        assertEquals("Mỹ phẩm", created.name());
        assertEquals("my-pham", created.slug());
        assertEquals(List.of(created), publicController.list());
        verify(categoryRepository).existsByNameIgnoreCase("Mỹ phẩm");
        verify(categoryRepository).save(any(Category.class));
        verify(categoryRepository).findAllByActiveTrueOrderByNameAsc();
    }

    @Test
    void createRejectsDuplicateNameWithoutSavingAnotherCategory() {
        storedCategories.add(new Category("Điện tử", "dien-tu"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.create("  điện tử "));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void createRejectsNameThatCannotProduceASlug() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.create("@@@"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(categoryRepository, never()).save(any(Category.class));
    }
}
