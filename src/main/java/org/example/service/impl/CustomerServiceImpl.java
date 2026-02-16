package org.example.service.impl;

import org.example.model.Customer;
import org.example.repository.CustomerRepository;
import org.example.service.interfaces.CustomerService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository repository){
        this.customerRepository=repository;
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("Покупатель не найден с id: " + customerId));
    }

    @Override
    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomer(Long customerId, Customer updatedCustomer) {
    return customerRepository.findById(customerId)
            .map(existingCustomer -> {
                existingCustomer.setFirstName(updatedCustomer.getFirstName());
                existingCustomer.setLastName(updatedCustomer.getLastName());
                existingCustomer.setEmail(updatedCustomer.getEmail());
                existingCustomer.setContactNumber(updatedCustomer.getContactNumber());
                return customerRepository.save(existingCustomer);
            })
            .orElseThrow(() -> new NoSuchElementException("Покупатель не найден с id: " + customerId));
}

    @Override
    public void deleteCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NoSuchElementException("Покупатель не найден с id: " + customerId);
        }
        customerRepository.deleteById(customerId);
    }
}