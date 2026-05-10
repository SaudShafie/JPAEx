package org.example.jpaex.Service;

import lombok.RequiredArgsConstructor;
import org.example.jpaex.Model.Product;
import org.example.jpaex.Repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductService {
private final ProductRepository productRepository;

    public List<Product> getProducts() {
        return productRepository.findAll();
    }
    public void addProduct(Product product){
        productRepository.save(product);
    }
    public Boolean updateProduct(Integer id , Product product){
        Product product1 = getById(id);
        if (product1==null) return false;
        product1.setCategoryId(product.getCategoryId());
        product1.setName(product.getName());
        product1.setPrice(product.getPrice());
        product1.setCostPrice(product.getCostPrice());
        productRepository.save(product1);
        return true;
    }
    public Boolean deleteProduct(Integer id){
        Product product1 = getById(id);
        if (product1==null) return false;
        productRepository.delete(product1);
        return true;
    }

    public boolean checkId(Integer productId) {
        return getById(productId) != null;
    }

    public Product getById(Integer productId) {
        for (Product x : productRepository.findAll()) {
            if (Objects.equals(x.getId(), productId)) {
                return x;
            }
        }
        return null;
    }
}
