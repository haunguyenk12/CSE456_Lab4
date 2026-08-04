package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Customer;

public interface CustomerService {

    Customer createCustomer(String fullName, String email, String phone);
}
