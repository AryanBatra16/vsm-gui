package com.service.utils;

import com.service.records.ServiceRecord;
import com.service.data.Customer;
import com.service.data.Vehicle;
import com.service.parts.Part;
import com.service.parts.MechanicalPart;
import com.service.parts.BodyPart;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final String LOG_FILE = "service_data.csv";
    private static final String USERS_FILE = "users.csv";
    private static final String PENDING_FILE = "pending_services.csv";

    public void saveUsers(List<Customer> customers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            writer.println("Name,Phone,Password,IsAdmin,ServiceCount");
            for (Customer c : customers) {
                writer.println(c.toString()); 
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not save user data.");
        }
    }

    public List<Customer> loadUsers() {
        List<Customer> loadedCustomers = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) return loadedCustomers; 

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    loadedCustomers.add(new Customer(parts[0], parts[1], parts[2], Boolean.parseBoolean(parts[3]), Integer.parseInt(parts[4])));
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not load user data.");
        }
        return loadedCustomers;
    }

    public void saveServiceLog(ServiceRecord record) {
        boolean fileExists = new File(LOG_FILE).exists();
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            if (!fileExists) {
                writer.println("Customer Name,Customer Phone,Vehicle Plate,Issue Description,Parts Cost,Labor Cost,Discount,Total Bill");
            }
            String customer = record.getCustomer().getName().replace(",", " ");
            String phone = record.getCustomer().getPhone();
            String plate = record.getVehicle().getLicensePlate();
            String issue = record.getCustomerIssue().replace(",", ";");
            
            writer.printf("%s,%s,%s,%s,%.2f,%.2f,%.2f,%.2f%n", 
                customer, phone, plate, issue, 
                record.getPartsCost(), record.getLaborCost(), 
                record.getDiscount(), record.getTotalServiceCost()
            );
        } catch (IOException e) {
            System.err.println("Error: Could not write to log file.");
        }
    }

    public String loadAllServiceLogs() {
        StringBuilder logText = new StringBuilder();
        File file = new File(LOG_FILE);
        if (!file.exists()) return "No records found.";

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            reader.readLine(); // skip header
            int count = 0;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 8) {
                    count++;
                    logText.append("Log #").append(count).append("\n");
                    logText.append(" Customer: ").append(data[0]).append("\n");
                    logText.append(" Phone:    ").append(data[1]).append("\n");
                    logText.append(" Vehicle:  ").append(data[2]).append("\n");
                    logText.append(" Issue:    ").append(data[3]).append("\n");
                    logText.append(" Total:    Rs. ").append(data[7]).append("\n");
                    logText.append("---------------------------\n");
                }
            }
            if (count == 0) return "File exists but is empty.";
            return logText.toString();
        } catch (IOException e) {
            return "Error reading log file.";
        }
    }
    
    public List<String[]> loadCompletedServicesForCustomer(String customerPhone) {
        List<String[]> completedServices = new ArrayList<>();
        File file = new File(LOG_FILE);
        if (!file.exists()) return completedServices;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            reader.readLine(); // skip header: Customer Name,Customer Phone,Vehicle Plate,Issue Description,Parts Cost,Labor Cost,Discount,Total Bill
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 8 && data[1].equals(customerPhone)) {
                    completedServices.add(data);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading completed services.");
        }
        return completedServices;
    }
    
    public void savePendingServices(List<ServiceRecord> pendingServices) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PENDING_FILE))) {
            writer.println("ServiceId,CustomerName,CustomerPhone,VehicleModel,VehiclePlate,IsUnderWarranty,Issue,Status,MechanicNotes,Parts");
            for (ServiceRecord sr : pendingServices) {
                StringBuilder partsStr = new StringBuilder();
                for (Part p : sr.getPartsUsed()) {
                    String partType = (p instanceof MechanicalPart) ? "M" : "B";
                    partsStr.append(partType).append(":").append(p.getPartName()).append(":").append(p.getPartCost()).append(";");
                }
                
                writer.printf("%d,%s,%s,%s,%s,%b,%s,%s,%s,%s%n",
                    sr.getServiceId(),
                    sr.getCustomer().getName().replace(",", " "),
                    sr.getCustomer().getPhone(),
                    sr.getVehicle().getModel().replace(",", " "),
                    sr.getVehicle().getLicensePlate(),
                    sr.getVehicle().isUnderWarranty(),
                    sr.getCustomerIssue().replace(",", ";"),
                    sr.getStatus(),
                    sr.getMechanicNotes().replace(",", ";"),
                    partsStr.toString()
                );
            }
        } catch (IOException e) {
            System.err.println("Error: Could not save pending services.");
        }
    }
    
    public List<ServiceRecord> loadPendingServices(List<Customer> customers) {
        List<ServiceRecord> pendingServices = new ArrayList<>();
        File file = new File(PENDING_FILE);
        if (!file.exists()) return pendingServices;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 10) {
                    // Find or create customer
                    Customer customer = null;
                    for (Customer c : customers) {
                        if (c.getPhone().equals(data[2])) {
                            customer = c;
                            break;
                        }
                    }
                    if (customer == null) continue; // Skip if customer not found
                    
                    // Create vehicle
                    Vehicle vehicle = new Vehicle("", data[3], data[4], Boolean.parseBoolean(data[5]));
                    
                    // Create service record with original ID
                    ServiceRecord sr = new ServiceRecord(customer, vehicle, data[6].replace(";", ","));
                    sr.setServiceIdFromFile(Integer.parseInt(data[0]));
                    sr.setStatus(data[7]);
                    if (!data[8].equals("No notes yet.")) {
                        sr.setMechanicNotes(data[8].replace(";", ","));
                    }
                    
                    // Add parts
                    if (data.length > 9 && !data[9].isEmpty()) {
                        String[] parts = data[9].split(";");
                        for (String partStr : parts) {
                            if (!partStr.isEmpty()) {
                                String[] partData = partStr.split(":");
                                if (partData.length >= 3) {
                                    String type = partData[0];
                                    String name = partData[1];
                                    double cost = Double.parseDouble(partData[2]);
                                    Part part;
                                    if (type.equals("M")) {
                                        part = new MechanicalPart(name, cost);
                                    } else {
                                        part = new BodyPart(name, cost);
                                    }
                                    sr.addPart(part);
                                }
                            }
                        }
                    }
                    
                    pendingServices.add(sr);
                }
            }
        } catch (IOException e) {
            System.err.println("Error: Could not load pending services.");
        }
        return pendingServices;
    }
}