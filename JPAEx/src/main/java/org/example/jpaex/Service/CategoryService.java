package org.example.jpaex.Service;

import lombok.RequiredArgsConstructor;
import org.example.jpaex.Model.Category;
import org.example.jpaex.Repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public List<Category> getCategories() {
        return categoryRepository.findAll();
    }
    public void addCategory(Category category){
        categoryRepository.save(category);
    }
    public Boolean updateCategory(Integer id,Category category){
        Category category1 = getById(id);
        if (category1==null)return false;
        category1.setName(category.getName());
        categoryRepository.save(category1);
        return true;
    }
    public Boolean deleteCategory(Integer id){
        Category category1 = getById(id);
        if (category1==null)return false;
        categoryRepository.delete(category1);
        return true;
    }

    private Category getById(Integer id) {
        for (Category x : categoryRepository.findAll()) {
            if (Objects.equals(x.getId(), id)) {
                return x;
            }
        }
        return null;
    }

}
