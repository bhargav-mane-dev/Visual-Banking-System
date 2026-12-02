package com.vbs.demo.repositories;

import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepo extends JpaRepository<Transactions,Integer> {

}
