package org.example.jpaex.Service;


import lombok.RequiredArgsConstructor;
import org.example.jpaex.Model.Product;
import org.example.jpaex.Model.User;
import org.example.jpaex.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;


    private final Map<Integer, ArrayList<Integer[]>> purchaseHistory = new ConcurrentHashMap<>();

    private ArrayList<Integer[]> purchasesFor(Integer userId) {
        return purchaseHistory.computeIfAbsent(userId, k -> new ArrayList<>());
    }


    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public void addUser(User user) {
        userRepository.save(user);
    }

    public Boolean updateUser(Integer id, User user) {
        User user1 = getById(id);
        if (user1 == null) return false;
        user1.setBalance(user.getBalance());
        user1.setRole(user.getRole());
        user1.setEmail(user.getEmail());
        user1.setPassword(user.getPassword());
        user1.setUsername(user.getUsername());
        userRepository.save(user1);
        return true;
    }

    public boolean deleteUser(Integer id) {
        User user1 = getById(id);
        if (user1 == null) return false;
        userRepository.delete(user1);
        purchaseHistory.remove(id);
        return true;
    }

    public boolean checkId(Integer userId) {
        return getById(userId) != null;
    }

    public boolean isCustomer(Integer userId) {
        User user1 = getById(userId);
        if (user1 == null) return false;
        if (user1.getRole().equals("Admin")) return false;
        return true;
    }

    public boolean checkProductId(Integer productId) {
        return productService.checkId(productId);
    }

    public Integer findBestOfferMerchantId(Integer productId, Integer quantity) {
        return merchantStockService.findBestOfferMerchantId(productId, quantity);

    }

    public Product getProductById(Integer productId) {
        return productService.getById(productId);
    }

    public User getById(Integer userId) {
        for (User x : userRepository.findAll()) {
            if (Objects.equals(x.getId(), userId)) {
                return x;
            }
        }
        return null;
    }

    public void reduceStock(Integer productId, Integer merchantId, Integer quantity) {
        merchantStockService.reduceStock(productId, merchantId, quantity);

    }

    public void deductFromBalance(Integer userId, double v) {
        User x = getById(userId);
        if (x == null) return;
        x.setBalance(x.getBalance() - v);
        userRepository.save(x);
    }

    public void addPurchase(Integer userId, Integer productId, Integer bestMerchantId, Integer quantity) {
        if (getById(userId) == null) return;
        ArrayList<Integer[]> list = purchasesFor(userId);
        synchronized (list) {
            list.add(new Integer[]{productId, bestMerchantId, quantity});
        }
    }

//    public void increaseStock(Integer productId, Integer merchantId, int quantity) {
//        merchantStockService.increaseStock(productId, merchantId, quantity);
//    }


    public boolean checkMerchantId(Integer merchantId) {
        return merchantService.checkMerchantId(merchantId);
    }

    public int getQuantityAndCancelPurchase(Integer userId, Integer productId, Integer merchantId) {
        if (getById(userId) == null) return 0;
        ArrayList<Integer[]> purchases = purchasesFor(userId);
        synchronized (purchases) {
            for (int i = 0; i < purchases.size(); i++) {
                Integer[] purchase = purchases.get(i);
                if (purchase.length >= 3
                        && purchase[0].equals(productId)
                        && purchase[1].equals(merchantId)) {
                    Integer quantity = purchase[2];
                    purchases.remove(i);
                    return quantity;
                }
            }
        }
        return 0;
    }

    public void increaseStock(Integer productId, Integer merchantId, int quantity) {
        merchantStockService.increaseStock(productId, merchantId, quantity);
    }

    public void addToBalance(Integer userId, double v) {
        User x = getById(userId);
        if (x == null) return;
        x.setBalance(x.getBalance() + v);
        userRepository.save(x);
    }

    public ArrayList<Integer[]> getPurchasesByUserId(Integer userId) {
        if (getById(userId) == null) return new ArrayList<>();
        ArrayList<Integer[]> list = purchasesFor(userId);
        synchronized (list) {
            return new ArrayList<>(list);
        }
    }
}
