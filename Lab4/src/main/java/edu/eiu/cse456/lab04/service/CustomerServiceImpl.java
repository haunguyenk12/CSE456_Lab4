package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Customer;
import edu.eiu.cse456.lab04.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer createCustomer(String fullName, String email, String phone) {
        Customer customer = new Customer(fullName, email, phone);
        return customerRepository.save(customer);
    }
}
