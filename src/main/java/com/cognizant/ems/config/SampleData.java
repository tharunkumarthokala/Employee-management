package com.cognizant.ems.config;

import com.cognizant.ems.model.Employee;
import com.cognizant.ems.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class SampleData {
    @Bean CommandLineRunner seedEmployees(EmployeeRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            String[][] rows = {
                {"Aarav","Sharma","aarav.sharma@example.com","IT","Java Developer","Hyderabad","9876501001"},
                {"Diya","Reddy","diya.reddy@example.com","HR","HR Executive","Hyderabad","9876501002"},
                {"Arjun","Patel","arjun.patel@example.com","Finance","Accountant","Pune","9876501003"},
                {"Ananya","Iyer","ananya.iyer@example.com","IT","QA Engineer","Chennai","9876501004"},
                {"Vihaan","Gupta","vihaan.gupta@example.com","Sales","Sales Executive","Mumbai","9876501005"},
                {"Ishita","Nair","ishita.nair@example.com","Marketing","Analyst","Kochi","9876501006"},
                {"Kabir","Mehta","kabir.mehta@example.com","Operations","Coordinator","Bengaluru","9876501007"},
                {"Saanvi","Rao","saanvi.rao@example.com","IT","Developer","Hyderabad","9876501008"},
                {"Reyansh","Verma","reyansh.verma@example.com","Finance","Analyst","Delhi","9876501009"},
                {"Myra","Joshi","myra.joshi@example.com","HR","Recruiter","Pune","9876501010"},
                {"Advik","Kumar","advik.kumar@example.com","Operations","Executive","Chennai","9876501011"},
                {"Aadhya","Menon","aadhya.menon@example.com","Sales","Account Manager","Mumbai","9876501012"}
            };
            for (String[] r: rows) {
                Employee e=new Employee(); e.setFirstName(r[0]); e.setLastName(r[1]); e.setEmail(r[2]);
                e.setDepartment(r[3]); e.setDesignation(r[4]); e.setCity(r[5]); e.setPhone(r[6]);
                e.setSalary(new BigDecimal("550000")); e.setStatus("Active"); e.setEmploymentType("Full Time");
                e.setJoinDate(LocalDate.now().minusMonths(6)); repo.save(e);
            }
        };
    }
}
