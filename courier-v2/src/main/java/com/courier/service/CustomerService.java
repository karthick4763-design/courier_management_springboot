package com.courier.service;

import com.courier.dto.BookCourierRequest;
import com.courier.dto.RegisterCustomerRequest;
import com.courier.model.Courier;
import com.courier.model.Customer;
import com.courier.model.Employee;
import com.courier.model.Payment;
import com.courier.repository.CourierRepository;
import com.courier.repository.CustomerRepository;
import com.courier.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * CustomerService — contains the business logic from the CUSTOMER section of MainApp.
 *
 * Original operations mapped:
 *   registerCustomer()  → registerCustomer(request)
 *   case 1 (book)       → bookCourier(username, request)
 *   case 2 (view)       → getMyCouriers(username)
 *   findNearestEmployee → findNearestEmployee(destPin)  [exact algorithm preserved]
 */
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private AuthService authService;

    /**
     * Registers a new customer.
     * Original: signUpCustomer → customers.add(new Customer(...))
     */
    public String registerCustomer(RegisterCustomerRequest req) {
        boolean signedUp = authService.signUpCustomer(req.getUsername(), req.getPassword());
        if (!signedUp) {
            return "Username already exists!";
        }
        Customer customer = new Customer(req.getName(), req.getAddress(),
                                         req.getPhone(), req.getUsername());
        customerRepository.save(customer);
        return "Registration Successful!";
    }

    /**
     * Books a new courier for the logged-in customer.
     * Original:
     *   Employee emp = findNearestEmployee(destPin);
     *   Courier newCourier = new Courier(current, rec, dest, w, emp);
     *   couriers.add(newCourier);
     *   Payment.makePayment(newCourier.getCost());
     */
    public Map<String, Object> bookCourier(String username, BookCourierRequest req) {
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + username));

        Employee emp = findNearestEmployee(req.getDestinationPincode());
        if (emp == null) {
            return Map.of("error", "No employee currently ON_WORK!");
        }

        Courier newCourier = new Courier(customer, req.getReceiverName(),
                                          req.getDestination(), req.getWeight(), emp);
        courierRepository.save(newCourier);

        // Original: Payment.makePayment(newCourier.getCost());
        Payment.makePayment(newCourier.getCost());

        return Map.of(
            "message",    "Courier Booked!",
            "trackingID", newCourier.getTrackingID(),
            "cost",       "Rs." + newCourier.getCost(),
            "assignedTo", emp.getName()
        );
    }

    /**
     * Returns all couriers sent by this customer.
     * Original: for (Courier c : couriers) { if (c.getSender() == current) print... }
     */
    public List<Courier> getMyCouriers(String username) {
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + username));
        return courierRepository.findBySender(customer);
    }

    /**
     * Pincode-based employee assignment — EXACT algorithm from original MainApp:
     *
     *   for (Employee e : employees) {
     *       if (!e.getAvailability().equals("ON_WORK")) continue;
     *       int diff = Math.abs(e.getPincode() - destPin);
     *       if (diff == 0)    return e;
     *       if (diff < minDiff) { minDiff = diff; nearest = e; }
     *   }
     */
    private Employee findNearestEmployee(int destPin) {
        List<Employee> employees = employeeRepository.findAll();

        if (employees.isEmpty()) {
            return null;
        }

        Employee nearest = null;
        int minDiff = Integer.MAX_VALUE;

        for (Employee e : employees) {
            if (!e.getAvailability().equals("ON_WORK")) continue;

            int diff = Math.abs(e.getPincode() - destPin);
            if (diff == 0)       return e;
            if (diff < minDiff)  { minDiff = diff; nearest = e; }
        }

        return nearest;   // null if no employee is ON_WORK
    }
}
