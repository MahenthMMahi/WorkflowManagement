package com.puppa.tm.utility.dataSeeder;

import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.area.AreaRepository;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.floor.FloorRepository;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.repository.assignee.AssigneeRepository;
import com.puppa.tm.entity.assignee.Assignee;
import com.puppa.tm.utility.assignee.AssigneeStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.puppa.tm.config.security.Role;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    
    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private FloorRepository floorRepository;

    @Autowired
    private AreaRepository areaRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AssigneeRepository assigneeRepository;

    @Override
    public void run(String... args) throws Exception {
        seedCompanies();
        seedUsers();
        seedBuildings();
        seedFloors();
        seedAreas();
        seedAssignees();
    }

    private void seedCompanies() {
        if (companyRepository.count() == 0) { // Check if there are any companies
            Company company1 = new Company();
            company1.setName("Company One");
            company1.setAddress("123 Business Rd, City, Country");
            company1.setEmail("contact@companyone.com");
            company1.setPhone("+1 123-456-7890");
            company1.setIsDeleted(false);

            Company company2 = new Company();
            company2.setName("Company Two");
            company2.setAddress("456 Corporate Ave, City, Country");
            company2.setEmail("contact@companytwo.com");
            company2.setPhone("+1 987-654-3210");
            company2.setIsDeleted(false);

            companyRepository.saveAll(Arrays.asList(company1, company2));
        }
    }

    private void seedUsers() {
        if (userRepository.count() == 0) { // Check if there are any users
            // Assuming companyId is already created, here using example company IDs 1 and 2
            Long companyId1 = 1L;
            Long companyId2 = 2L;

            // Create workflow lists (for example, assign workflows as empty lists)
            List<Long> workflows1 = Collections.emptyList();  // Empty list for workflows
            List<Long> workflows2 = Collections.emptyList();  // Empty list for workflows

            // Encrypt passwords using the passwordEncoder
            String password1 = passwordEncoder.encode("password123");
            String password2 = passwordEncoder.encode("password123");

            // Create the user instances with necessary details
            User user1 = new User();
            user1.setUsername("john.doe");
            user1.setEmail("john.doe@example.com");
            user1.setPassword(password1);  // Set encoded password
            user1.setFirstName("John");
            user1.setLastName("Doe");
            user1.setCompanyId(companyId1);
            user1.setWorkflows(workflows1);
            user1.setRole(Role.ADMIN);
            user1.setDeleted(false);
            user1.setCreatedAt(LocalDateTime.now());
            user1.setUpdatedAt(LocalDateTime.now());

            User user2 = new User();
            user2.setUsername("jane.doe");
            user2.setEmail("jane.doe@example.com");
            user2.setPassword(password2);  // Set encoded password
            user2.setFirstName("Jane");
            user2.setLastName("Doe");
            user2.setCompanyId(companyId2);
            user2.setWorkflows(workflows2);
            user2.setRole(Role.ADMIN);
            user2.setDeleted(false);
            user2.setCreatedAt(LocalDateTime.now());
            user2.setUpdatedAt(LocalDateTime.now());

            // Save users to repository
            userRepository.saveAll(Arrays.asList(user1, user2));
        }
    }

    private void seedBuildings() {
        if (buildingRepository.count() == 0) { // Check if there are any buildings
            // Assuming companyId is already created, here using example company IDs 1 and 2
            Company company1 = companyRepository.findById(1L).orElse(null); // Fetch company with ID 1
            Company company2 = companyRepository.findById(2L).orElse(null); // Fetch company with ID 2

            if (company1 != null && company2 != null) {
                // Create Building instances with necessary details
                Building building1 = new Building();
                building1.setName("Building One");
                building1.setBuildingCode(101);  // Example building code
                building1.setCompany(company1);  // Associate with company 1
                building1.setIsDeleted(false);

                Building building2 = new Building();
                building2.setName("Building Two");
                building2.setBuildingCode(102);  // Example building code
                building2.setCompany(company2);  // Associate with company 2
                building2.setIsDeleted(false);

                // Save buildings to repository
                buildingRepository.saveAll(Arrays.asList(building1, building2));
            }
        }
    }

    private void seedFloors() {
        if (floorRepository.count() == 0) { // Check if there are any floors
            // Assuming buildingId 1 and 2 already exist
            Building building1 = buildingRepository.findById(1L).orElse(null); // Fetch building with ID 1
            Building building2 = buildingRepository.findById(2L).orElse(null); // Fetch building with ID 2

            // Assuming companyId 1 and 2 already exist
            Company company1 = companyRepository.findById(1L).orElse(null); // Fetch company with ID 1
            Company company2 = companyRepository.findById(2L).orElse(null); // Fetch company with ID 2

            if (building1 != null && building2 != null && company1 != null && company2 != null) {
                // Create Floor instances with necessary details
                Floor floor1 = new Floor();
                floor1.setName("Floor 1");
                floor1.setFloorCode(101101);  // Example floor code
                floor1.setBuilding(building1);  // Associate with building 1
                floor1.setCompany(company1);  // Associate with company 1
                floor1.setIsDeleted(false);

                Floor floor2 = new Floor();
                floor2.setName("Floor 2");
                floor2.setFloorCode(102102);  // Example floor code
                floor2.setBuilding(building2);  // Associate with building 2
                floor2.setCompany(company2);  // Associate with company 2
                floor2.setIsDeleted(false);

                // Save floors to repository
                floorRepository.saveAll(Arrays.asList(floor1, floor2));
            }
        }
    }

    private void seedAreas() {
        if (areaRepository.count() == 0) { // Check if there are any areas
            // Assuming floorId, buildingId, and companyId already exist
            Floor floor1 = floorRepository.findById(1L).orElse(null); // Fetch floor with ID 1
            Floor floor2 = floorRepository.findById(2L).orElse(null); // Fetch floor with ID 2

            Building building1 = buildingRepository.findById(1L).orElse(null); // Fetch building with ID 1
            Building building2 = buildingRepository.findById(2L).orElse(null); // Fetch building with ID 2

            Company company1 = companyRepository.findById(1L).orElse(null); // Fetch company with ID 1
            Company company2 = companyRepository.findById(2L).orElse(null); // Fetch company with ID 2

            if (floor1 != null && floor2 != null && building1 != null && building2 != null && company1 != null && company2 != null) {
                // Create Area instances with necessary details
                Area area1 = new Area();
                area1.setName("Area A");
                area1.setAreaCode(101101101);  // Example area code
                area1.setFloor(floor1);   // Associate with floor 1
                area1.setBuilding(building1); // Associate with building 1
                area1.setCompany(company1); // Associate with company 1
                area1.setIsDeleted(false);

                Area area2 = new Area();
                area2.setName("Area B");
                area2.setAreaCode(102102102);  // Example area code
                area2.setFloor(floor2);   // Associate with floor 2
                area2.setBuilding(building2); // Associate with building 2
                area2.setCompany(company2); // Associate with company 2
                area2.setIsDeleted(false);

                // Save areas to repository
                areaRepository.saveAll(Arrays.asList(area1, area2));
            }
        }
    }

    private void seedAssignees() {
        if (assigneeRepository.count() == 0) {
            Company company1 = companyRepository.findById(1L).orElse(null);
            Company company2 = companyRepository.findById(2L).orElse(null);
            Area area1 = areaRepository.findById(1L).orElse(null);
            Area area2 = areaRepository.findById(2L).orElse(null);
            User user1 = userRepository.findByUsernameAndIsDeletedFalse("john.doe").orElse(null);
            User user2 = userRepository.findByUsernameAndIsDeletedFalse("jane.doe").orElse(null);

            if (company1 != null && company2 != null && area1 != null && area2 != null && user1 != null && user2 != null) {
                String encodedPassword = passwordEncoder.encode("password123");

                Assignee assignee1 = new Assignee();
                assignee1.setName("Assignee One");
                assignee1.setUsername("assignee.one");
                assignee1.setEmail("assignee.one@example.com");
                assignee1.setPassword(encodedPassword);
                assignee1.setPhone("1234567890");
                assignee1.setGender("Male");
                assignee1.setHomeLocation(area1);
                assignee1.setCompany(company1);
                assignee1.setStatus(AssigneeStatus.OFF_DUTY);
                assignee1.setCreatedBy(user1);
                assignee1.setCreatedAt(LocalDateTime.now());
                assignee1.setUpdatedAt(LocalDateTime.now());
                assignee1.setActive(true);

                Assignee assignee2 = new Assignee();
                assignee2.setName("Assignee Two");
                assignee2.setUsername("assignee.two");
                assignee2.setEmail("assignee.two@example.com");
                assignee2.setPassword(encodedPassword);
                assignee2.setPhone("0987654321");
                assignee2.setGender("Female");
                assignee2.setHomeLocation(area2);
                assignee2.setCompany(company2);
                assignee2.setStatus(AssigneeStatus.AVAILABLE);
                assignee2.setCreatedBy(user2);
                assignee2.setCreatedAt(LocalDateTime.now());
                assignee2.setUpdatedAt(LocalDateTime.now());
                assignee2.setActive(true);

                assigneeRepository.saveAll(Arrays.asList(assignee1, assignee2));
            }
        }
    }
}

