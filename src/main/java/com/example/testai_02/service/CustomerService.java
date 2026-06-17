package com.example.testai_02.service;

import com.example.testai_02.entity.Customer;
import com.example.testai_02.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

    @Transactional
    public Customer save(Customer customer) {
        validateUniqueContact(customer.getEmail(), customer.getPhone(), customer.getId());
        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteById(Long id) {
        customerRepository.deleteById(id);
    }

    public void validateUniqueContact(String email, String phone, Long excludeId) {
        if (excludeId == null) {
            if (customerRepository.existsByEmail(email)) {
                throw new DuplicateContactException("email", "Email đã tồn tại trong hệ thống");
            }
            if (customerRepository.existsByPhone(phone)) {
                throw new DuplicateContactException("phone", "Số điện thoại đã tồn tại trong hệ thống");
            }
        } else {
            if (customerRepository.existsByEmailAndIdNot(email, excludeId)) {
                throw new DuplicateContactException("email", "Email đã tồn tại trong hệ thống");
            }
            if (customerRepository.existsByPhoneAndIdNot(phone, excludeId)) {
                throw new DuplicateContactException("phone", "Số điện thoại đã tồn tại trong hệ thống");
            }
        }
    }
}
