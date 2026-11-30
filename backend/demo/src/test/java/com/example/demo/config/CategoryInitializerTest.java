package com.example.demo.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import com.example.demo.model.Category;
import com.example.demo.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryInitializerTest {

    @Mock private CategoryRepository categoryRepository;

    @Test
    void createsSevenDefaultCategoriesOnEmptyTableAndDoesNotDuplicateThemOnRerun() throws Exception {
        Set<String> storedNames = new HashSet<>();
        List<String> savedNames = new ArrayList<>();
        when(categoryRepository.existsByNameIgnoreCase(any())).thenAnswer(invocation ->
                storedNames.contains(((String) invocation.getArgument(0)).toLowerCase(java.util.Locale.ROOT)));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            String normalizedName = category.getName().toLowerCase(java.util.Locale.ROOT);
            savedNames.add(normalizedName);
            storedNames.add(normalizedName);
            return category;
        });
        CategoryInitializer initializer = new CategoryInitializer(categoryRepository);
        DefaultApplicationArguments arguments = new DefaultApplicationArguments();

        initializer.run(arguments);
        initializer.run(arguments);

        assertEquals(Set.of("điện tử", "xe cộ", "bất động sản", "thời trang", "đồ gia dụng", "thú cưng", "khác"), storedNames);
        assertEquals(7, savedNames.size());
    }
}
