package com.service.core;

import com.service.data.Customer;
import com.service.data.Vehicle;
import com.service.parts.Part;
import com.service.records.ServiceRecord;
import com.service.records.Technician;
import com.service.utils.FileHandler;
import java.util.ArrayList;
import java.util.List;

public class ServiceManager {

    private List<ServiceRecord> pendingServices;
    private List<Customer> customers;
    private Technician[] technicians;
    private FileHandler fileHandler;
    private Customer loggedInUser; 

    public ServiceManager() {
        this.pendingServices = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.fileHandler = new FileHandler();
        
        this.technicians = new Technician[2];
        this.technicians[0] = new Technician("Bob", "Mechanical");
        this.technicians[1] = new Technician("Alice", "Bodywork");
        
        this.customers = fileHandler.loadUsers();

        if (this.customers.isEmpty()) {
            Customer adminUser = new Customer("System Admin", "admin", "1234", true, 0);
            this.customers.add(adminUser);
            fileHandler.saveUsers(this.customers); 
        }
        
        // Load pending services
        this.pendingServices = fileHandler.loadPendingServices(this.customers);
    }

    public boolean login(String phone, String password) {
        Customer user = findCustomer(phone);
        if (user != null && user.checkPassword(password)) {
            this.loggedInUser = user;
            return true;
        }
        return false;
    }

    public void logout() { this.loggedInUser = null; }
    public Customer getLoggedInUser() { return this.loggedInUser; }

    public boolean registerCustomer(String name, String phone, String password) {
        if (findCustomer(phone) != null) return false;
        customers.add(new Customer(name, phone, password, false, 0));
        fileHandler.saveUsers(customers); 
        return true;
    }

    public Customer findCustomer(String phone) {
        for (Customer c : customers) {
            if (c.getPhone().equals(phone)) return c;
        }
        return null;
    }

    public Customer createCustomer(String name, String phone) {
        Customer newCustomer = new Customer(name, phone, "12345", false, 0);
        customers.add(newCustomer);
        fileHandler.saveUsers(customers);
        return newCustomer;
    }

    public void bookService(Customer customer, Vehicle vehicle, String issue, List<Part> initialParts, String notes) {
        ServiceRecord newRecord = new ServiceRecord(customer, vehicle, issue);
        
        Technician tech = (issue.toLowerCase().contains("mechanical")) ? technicians[0] : technicians[1];
        newRecord.assignTechnician(tech);
        
        if (notes != null && !notes.isEmpty()) {
            newRecord.addMechanicNotes(notes);
        }
        
        for(Part p : initialParts) {
            newRecord.addPart(p);
        }
        
        pendingServices.add(newRecord);
        customer.incrementServiceCount();
        fileHandler.saveUsers(customers);
        fileHandler.savePendingServices(pendingServices);
    }

    public void completeAndBillService(ServiceRecord record) {
        record.calculateFinalBill();
        fileHandler.saveServiceLog(record);
        pendingServices.remove(record);
        fileHandler.savePendingServices(pendingServices);
    }
    
    public String loadLogs() {
        return fileHandler.loadAllServiceLogs();
    }
    
    public void updateCustomerData() {
        fileHandler.saveUsers(customers);
    }
    
    public void updatePendingServices() {
        fileHandler.savePendingServices(pendingServices);
    }

    // GUI Helpers
    public String[] getPendingServicesAsStrings() {
        if (pendingServices.isEmpty()) return new String[] { "No pending services." };
        String[] list = new String[pendingServices.size()];
        for(int i=0; i<pendingServices.size(); i++) {
            ServiceRecord r = pendingServices.get(i);
            list[i] = (i+1) + ": " + r.getVehicle().getLicensePlate() + " (" + r.getCustomer().getName() + ")";
        }
        return list;
    }
    
    public ServiceRecord getPendingServiceByIndex(int index) {
        if(index >=0 && index < pendingServices.size()) return pendingServices.get(index);
        return null;
    }
    
    public List<ServiceRecord> getPendingServices() {
        return new ArrayList<>(pendingServices);
    }
    
    public boolean removeService(int serviceId) {
        for (int i = 0; i < pendingServices.size(); i++) {
            if (pendingServices.get(i).getServiceId() == serviceId) {
                pendingServices.remove(i);
                fileHandler.savePendingServices(pendingServices);
                return true;
            }
        }
        return false;
    }
    
    public List<ServiceRecord> getCustomerPendingServices(Customer customer) {
        List<ServiceRecord> customerServices = new ArrayList<>();
        for (ServiceRecord sr : pendingServices) {
            if (sr.getCustomer().getPhone().equals(customer.getPhone())) {
                customerServices.add(sr);
            }
        }
        return customerServices;
    }
    
    public List<String[]> getCustomerCompletedServices(Customer customer) {
        return fileHandler.loadCompletedServicesForCustomer(customer.getPhone());
    }
}