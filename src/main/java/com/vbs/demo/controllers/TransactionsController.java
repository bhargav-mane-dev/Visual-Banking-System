package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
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

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj) {
        User sender = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("user not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec==null) return "User not found";
        if(sender.getBalance()<obj.getAmount()) return "Insufficient balance";
        if(sender.getId()==rec.getId()) return "Self Transfer not allowed";
        if(obj.getAmount()<=0)  return "Invalid amount";
        sender.setBalance(sender.getBalance() - obj.getAmount());
        rec.setBalance(rec.getBalance() + obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);

        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setAmount(obj.getAmount());
        t1.setDescription("Rs " + obj.getAmount() + " Sent to " + rec.getUsername());
        t1.setUserId(obj.getId());
        t1.setCurrBalance(sender.getBalance());

        t2.setAmount(obj.getAmount());
        t2.setDescription("Rs " + obj.getAmount() + " Received from " + sender.getUsername());
        t2.setUserId(rec.getId());
        t2.setCurrBalance(rec.getBalance());

        transactionRepo.save(t1);
        transactionRepo.save(t2);

        return "Transfer successful";
    }
}
