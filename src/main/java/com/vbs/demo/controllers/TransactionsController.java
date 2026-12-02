package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
public class TransactionsController {
    @Autowired
    TransactionRepo transactionRepo;
    @Autowired
    UserRepo userRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("user not found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setDescription("Rs " + obj.getAmount() + " deposited successful");
        t.setUserId(obj.getId());
        t.setCurrBalance(newBalance);
        transactionRepo.save(t);
        return "Deposit successful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("user not found"));
        double newBalance = user.getBalance() - obj.getAmount();
        if (newBalance < 0) {
            return "Insufficient balance";
        }
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setDescription("Rs " + obj.getAmount() + " withdrawn successful");
        t.setUserId(obj.getId());
        t.setCurrBalance(newBalance);
        transactionRepo.save(t);
        return "Withdrawal successful";
    }
}
