package org.example.jpaex.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jpaex.ApiResponse.ApiResponse;
import org.example.jpaex.Model.Product;
import org.example.jpaex.Model.User;
import org.example.jpaex.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController{
    private final UserService userService;

    @GetMapping("/get-users")
    public ResponseEntity<?> getUsers() {
        ArrayList<User> users = (ArrayList<User>) userService.getUsers();
        if (users.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("There is no users"));
        }
        return ResponseEntity.status(200).body(users);
    }

    @PostMapping("/add-user")
    public ResponseEntity<?> addUser(@RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        userService.addUser(user);
            return ResponseEntity.status(200).body(new ApiResponse("New user has been added"));

    }

    @PutMapping("/update-user/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Integer id, @RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }
        if (userService.updateUser(id, user)) {
            return ResponseEntity.status(200).body(new ApiResponse("user has been updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("user id not found!"));
    }

    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity.status(200).body(new ApiResponse("user has been deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("user id not found!"));
    }
    @PostMapping("/buy-quantity-of-product/{userId}/{productId}/{quantity}")
    public ResponseEntity<?> buyQuantityOfProduct(@PathVariable Integer userId, @PathVariable Integer productId, @PathVariable Integer quantity) {
        if (!userService.checkId(userId))
            return ResponseEntity.status(400).body(new ApiResponse("User id is not found"));
        if (!userService.isCustomer(userId))
            return ResponseEntity.status(400).body(new ApiResponse("Only Customer users can buy products"));
        if (!userService.checkProductId(productId))
            return ResponseEntity.status(400).body(new ApiResponse("Product id is not found"));
        if (quantity <= 0)
            return ResponseEntity.status(400).body(new ApiResponse("Quantity should be greater than zero"));

        Integer bestMerchantId = userService.findBestOfferMerchantId(productId, quantity);
        if (bestMerchantId == null)
            return ResponseEntity.status(400).body(new ApiResponse("No merchant can fulfill this quantity"));

        double price = userService.getProductById(productId).getPrice();
        double balance = userService.getById(userId).getBalance();
        boolean haveBalance = (balance >= (price * quantity));
        if (!haveBalance) return ResponseEntity.status(400).body(new ApiResponse("User balance is insufficient "));
        userService.reduceStock(productId, bestMerchantId,quantity);
        userService.deductFromBalance(userId, price*quantity);
        userService.addPurchase(userId, productId, bestMerchantId, quantity);
        return ResponseEntity.status(200).body(new ApiResponse("purchase has been made with merchant "
                + bestMerchantId + "!!! your new balance is " + (balance - (price * quantity))));
    }

    @GetMapping("/best-offer/{productId}/{quantity}")
    public ResponseEntity<?> getBestOffer(@PathVariable Integer productId, @PathVariable int quantity) {
        if (!userService.checkProductId(productId))
            return ResponseEntity.status(400).body(new ApiResponse("Product id is not found"));
        if (quantity <= 0)
            return ResponseEntity.status(400).body(new ApiResponse("Quantity should be greater than zero"));

        Integer bestMerchantId = userService.findBestOfferMerchantId(productId, quantity);
        if (bestMerchantId == null)
            return ResponseEntity.status(400).body(new ApiResponse("No merchant can fulfill this quantity"));

        double totalPrice = userService.getProductById(productId).getPrice() * quantity;
        return ResponseEntity.status(200).body(new ApiResponse("Best offer merchant: "
                + bestMerchantId + " | Total price: " + totalPrice));
    }
    @PutMapping("/refund/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> refund(@PathVariable Integer userId, @PathVariable Integer productId,@PathVariable Integer merchantId) {
        if (!userService.checkId(userId))
            return ResponseEntity.status(400).body(new ApiResponse("User id is not found"));
        if (!userService.isCustomer(userId))
            return ResponseEntity.status(400).body(new ApiResponse("Only Customer users can request refunds"));
        if (!userService.checkProductId(productId))
            return ResponseEntity.status(400).body(new ApiResponse("Product id is not found"));
        if (!userService.checkMerchantId(merchantId))
            return ResponseEntity.status(400).body(new ApiResponse("Merchant id is not found"));

        int quantity = userService.getQuantityAndCancelPurchase(userId, productId, merchantId);
        if (quantity == 0)
            return ResponseEntity.status(400).body(new ApiResponse("The purchase has never been made!!"));
        userService.increaseStock(productId,merchantId, quantity);
        userService.addToBalance(userId, (userService.getProductById(productId).getPrice() * quantity));
        return ResponseEntity.status(200).body(new ApiResponse("Refund is done"));
    }
    @PutMapping("/transfer-from-wallet/{userFromId}/{userToId}/{amount}")
    public ResponseEntity<?> transferFromWallet(@PathVariable Integer userFromId, @PathVariable Integer userToId, @PathVariable double amount) {
        if (!userService.checkId(userFromId)) return ResponseEntity.status(400).body(new ApiResponse("the user trying to transfer is not found"));
        if (!userService.checkId(userToId)) return ResponseEntity.status(400).body(new ApiResponse("the user you trying to transfer to is not found"));
        if (!userService.isCustomer(userFromId) || !userService.isCustomer(userToId))
            return ResponseEntity.status(400).body(new ApiResponse("Wallet transfer is allowed between Customer users only"));
        if (amount <= 0) return ResponseEntity.status(400).body(new ApiResponse("Transfer amount should be greater than zero"));
        double balance = userService.getById(userFromId).getBalance();
        boolean haveBalance = (balance >= amount);
        if (!haveBalance) return ResponseEntity.status(400).body(new ApiResponse("User balance is insufficient "));
        userService.deductFromBalance(userFromId, amount);
        userService.addToBalance(userToId, amount);
        return ResponseEntity.status(200).body(new ApiResponse("Transfer is Done successfully"));
    }

    @GetMapping("/get-user-purchases/{userId}")
    public ResponseEntity<?> getUserPurchases(@PathVariable Integer userId){
        if (!userService.checkId(userId))
            return ResponseEntity.status(400).body(new ApiResponse("User id is not found"));
        if (!userService.isCustomer(userId))
            return ResponseEntity.status(400).body(new ApiResponse("Only Customer users have purchase history"));
        ArrayList<Integer[]> purchases = userService.getPurchasesByUserId(userId);
        if (purchases.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("No purchases found for this user"));
        }
        return ResponseEntity.status(200).body(purchases);
    }
    @GetMapping("/admin-sales-summary/{adminId}")
    public ResponseEntity<?> getAdminSalesSummary(@PathVariable Integer adminId) {
        if (!userService.checkId(adminId))
            return ResponseEntity.status(400).body(new ApiResponse("User id is not found"));
        if (userService.isCustomer(adminId))
            return ResponseEntity.status(400).body(new ApiResponse("This endpoint is for Admin users only"));

        int totalOrders = 0;
        int totalItems = 0;
        double totalSales = 0;
        int customersWithPurchases = 0;

        for (User user : userService.getUsers()) {
            if (!userService.isCustomer(user.getId())) {
                continue;
            }
            ArrayList<Integer[]> purchases = userService.getPurchasesByUserId(user.getId());
            if (!purchases.isEmpty()) {
                customersWithPurchases++;
            }
            for (Integer[] purchase : purchases) {
                int quantity = purchase[2];
                Product product = userService.getProductById(purchase[0]);
                if (product == null) {
                    continue;
                }
                totalOrders++;
                totalItems += quantity;
                totalSales += product.getPrice() * quantity;
            }
        }
        String summaryMessage = "Admin sales summary | total orders: " + totalOrders
                + " | total items: " + totalItems
                + " | total sales: " + totalSales
                + " | customers with purchases: " + customersWithPurchases;
        return ResponseEntity.status(200).body(new ApiResponse(summaryMessage));
    }

}
