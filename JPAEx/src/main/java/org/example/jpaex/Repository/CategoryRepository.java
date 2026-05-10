package org.example.jpaex.Repository;

import org.example.jpaex.Model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface  CategoryRepository extends JpaRepository<Category,Integer> {
}
