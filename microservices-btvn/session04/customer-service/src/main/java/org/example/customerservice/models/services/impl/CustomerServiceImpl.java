package org.example.customerservice.models.services.impl;

import org.example.customerservice.exceptions.EmailAlreadyExistsException;
import org.example.customerservice.exceptions.InvalidCredentialsException;
import org.example.customerservice.exceptions.ResourceNotFoundException;
import org.example.customerservice.models.dto.requests.CustomerRequestDTO;
import org.example.customerservice.models.dto.requests.LoginRequestDTO;
import org.example.customerservice.models.dto.responses.CustomerResponseDTO;
import org.example.customerservice.models.entities.Customer;
import org.example.customerservice.models.mappers.CustomerMapper;
import org.example.customerservice.models.repositories.CustomerRepository;
import org.example.customerservice.models.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public CustomerResponseDTO register(CustomerRequestDTO request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email " + request.email() + " already exists");
        }
        Customer customer = customerMapper.toEntity(request);
        customer.setPassword(passwordEncoder.encode(request.password()));
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    public CustomerResponseDTO findById(Long id) {
        return customerMapper.toResponse(getCustomer(id));
    }

    @Override
    public List<CustomerResponseDTO> findAll() {
        return customerRepository.findAll().stream().map(customerMapper::toResponse).toList();
    }

    @Override
    public CustomerResponseDTO update(Long id, CustomerRequestDTO request) {
        Customer customer = getCustomer(id);
        if (!customer.getEmail().equals(request.email()) && customerRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email " + request.email() + " already exists");
        }
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setPassword(passwordEncoder.encode(request.password()));
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    public void delete(Long id) {
        customerRepository.delete(getCustomer(id));
    }

    @Override
    public CustomerResponseDTO login(LoginRequestDTO request) {
        Customer customer = customerRepository.findByEmail(request.email())
                .filter(c -> passwordEncoder.matches(request.password(), c.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException("email or password incorrect"));
        return customerMapper.toResponse(customer);
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer với ID " + id + " không tồn tại trên hệ thống!"));
    }
}
