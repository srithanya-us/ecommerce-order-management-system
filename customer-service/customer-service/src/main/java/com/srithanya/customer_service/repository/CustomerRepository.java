package com.srithanya.customer_service.repository;

import org.springframework.stereotype.Repository;

import com.srithanya.customer_service.model.Customer;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,Integer>{

}
