package com.example.skylerd288.bootstrap;

import com.example.skylerd288.dao.CustomerRepository;
import com.example.skylerd288.dao.DivisionRepository;
import com.example.skylerd288.entities.Customer;
import com.example.skylerd288.entities.Division;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BootstrapData implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final DivisionRepository divisionRepository;

    public BootstrapData(CustomerRepository customerRepository, DivisionRepository divisionRepository) {
        this.customerRepository = customerRepository;
        this.divisionRepository = divisionRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if(customerRepository.count() < 2) {
            Customer skyler = new Customer();
            skyler.setFirstName("Skyler");
            skyler.setLastName("Gassman");
            skyler.setAddress("123 Wyoming Street, Phoenix, AZ");
            skyler.setPostal_code("85379");
            skyler.setPhone("307-307-3077");
            Division division = divisionRepository.findById(17L).orElse(null);
            if (division != null) {
                skyler.setDivision(division);
            }
            customerRepository.save(skyler);

            Customer lisa = new Customer();
            lisa.setFirstName("Lisa");
            lisa.setLastName("Anthony");
            lisa.setAddress("333 CY Street, Orlando, FL");
            lisa.setPostal_code("92355");
            lisa.setPhone("567-309-1222");
            division = divisionRepository.findById(11L).orElse(null);
            if (division != null) {
                lisa.setDivision(division);
            }
            customerRepository.save(lisa);

            Customer phil = new Customer();
            phil.setFirstName("Phil");
            phil.setLastName("Gierke");
            phil.setAddress("765 Biltmore Street, Casper, WY");
            phil.setPostal_code("82609");
            phil.setPhone("123-456-7899");
            division = divisionRepository.findById(23L).orElse(null);
            if (division != null) {
                phil.setDivision(division);
            }
            customerRepository.save(phil);

            Customer nicole = new Customer();
            nicole.setFirstName("Nicole");
            nicole.setLastName("Lamb");
            nicole.setAddress("777 Lucky Street, Mesa, AZ");
            nicole.setPostal_code("85999");
            nicole.setPhone("888-888-8882");
            division = divisionRepository.findById(15L).orElse(null);
            if (division != null) {
                nicole.setDivision(division);
            }
            customerRepository.save(nicole);

            Customer jonas = new Customer();
            jonas.setFirstName("Jonas");
            jonas.setLastName("Farmer");
            jonas.setAddress("222 Plane Street, Denver, CO");
            jonas.setPostal_code("72356");
            jonas.setPhone("555-609-6767");
            division = divisionRepository.findById(13L).orElse(null);
            if (division != null) {
                jonas.setDivision(division);
            }
            customerRepository.save(jonas);

        }

    }
}
