package com.ticketflow.customerservice.service;

import com.ticketflow.customerservice.dto.CustomerRequest;
import com.ticketflow.customerservice.entities.Customer;
import com.ticketflow.customerservice.exceptions.CustomerNotFoundException;
import com.ticketflow.customerservice.exceptions.DuplicateEmailException;
import com.ticketflow.customerservice.kafka.CustomerProducer;
import com.ticketflow.customerservice.repos.CustomerRepo;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepo repo;
    private final CustomerProducer customerProducer;

    public CustomerService(CustomerRepo repo, CustomerProducer customerProducer) {
        this.repo = repo;
        this.customerProducer = customerProducer;
    }

    public Customer create(CustomerRequest request) {
        String email = normalize(request.email());
        if (repo.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        Customer saved = repo.save(new Customer(
                request.firstName(), request.lastName(), email, request.phone(), request.role()));

        String json = "{\"event\":\"CustomerCreated\",\"customerId\":" + saved.getId() + ",\"role\":\"" + saved.getRole() + "\"}";
        customerProducer.publishCustomerCreated(saved.getId(), json);

        return saved;
    }

    public Customer getOrCreateCurrentUser(String firstName, String lastName, String email, String role) {
        String normalizedEmail = normalize(email);
        return repo.findByEmail(normalizedEmail).orElseGet(() -> {
            Customer created = new Customer(
                    (firstName == null || firstName.isBlank()) ? "Utilisateur" : firstName,
                    (lastName == null || lastName.isBlank()) ? "TicketFlow" : lastName,
                    normalizedEmail,
                    "",
                    role
            );
            return repo.save(created);
        });
    }

    @Transactional(readOnly = true)
    public Customer get(Long id) {
        return repo.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Customer> list() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public List<Customer> listOrganizers() {
        return repo.findByRole("ORGANIZER");
    }

    public Customer update(Long id, CustomerRequest request) {
        Customer customer = get(id);
        String email = normalize(request.email());
        if (!customer.getEmail().equals(email) && repo.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        customer.update(request.firstName(), request.lastName(), email, request.phone(), request.role());
        return customer;
    }

    public void delete(Long id) {
        repo.delete(get(id));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
