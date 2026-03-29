package com.codesphere.user_service.infrastructure.config;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.infrastructure.keycloak.IdentityProviderService;
import com.codesphere.user_service.infrastructure.security.encoder.PasswordEncoder;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Data loader component that runs on application startup.
 * Creates default users including prelogin user, test users, and admin user.
 * All users are created in both the database and Keycloak.
 * 
 * @author CodeSphere Team
 * @version 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final IdentityProviderService identityProviderService;
    private final CustomerReadMapper customerReadMapper;
    
    @Value("${keycloak.prelogin-username:prelogin@system.local}")
    private String preloginUsername;
    
    @Value("${keycloak.prelogin-password:Prelogin@123!}")
    private String preloginPassword;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data loader...");
        
        // Create prelogin user in Keycloak (system user for bearer token generation)
        createPreloginUserIfNotExists();
        
        // Create default customer if not exists
        createCustomerIfNotExists("test@example.com", "Test", "User", "+1234567890", "Password123!");
        
        // Create the customer you're testing with
        createCustomerIfNotExists("user@example.com", "User", "Test", "+1987654321", "Password123!");
        
        // Create admin user
        createAdminUserIfNotExists("admin@example.com", "Admin", "User", "+1111111111", "AdminPassword123!");
        
        log.info("Data loader completed successfully.");
    }
    
    /**
     * Creates the prelogin user in Keycloak if it doesn't exist.
     * This user is used for system-level authentication and bearer token generation.
     */
    private void createPreloginUserIfNotExists() {
        try {
            // Check if prelogin user exists in Keycloak
            boolean exists = identityProviderService.userExists(preloginUsername);
            
            if (!exists) {
                log.info("Creating prelogin user in Keycloak: {}", preloginUsername);
                String keycloakId = identityProviderService.createUser(
                    preloginUsername,
                    "Prelogin",
                    "System",
                    preloginPassword,
                    UserType.CUSTOMER.name()
                );
                log.info("Prelogin user created in Keycloak with ID: {}", keycloakId);
                
                // Also create in database for consistency
                if (customerReadMapper.findByEmail(preloginUsername) == null) {
                    String hashedPassword = passwordEncoder.hash(preloginPassword);
                    Customer preloginUser = new Customer();
                    preloginUser.setEmail(preloginUsername);
                    preloginUser.setFirstName("Prelogin");
                    preloginUser.setLastName("System");
                    preloginUser.setPhone("+0000000000");
                    preloginUser.setPasswordHash(hashedPassword);
                    preloginUser.setStatus(AccountStatus.ACTIVE);
                    preloginUser.setEmailVerified(true);
                    preloginUser.setPhoneVerified(true);
                    preloginUser.setKeycloakId(keycloakId);
                    customerRepository.save(preloginUser);
                    log.info("Prelogin user created in database: {}", preloginUsername);
                }
            } else {
                log.info("Prelogin user already exists in Keycloak: {}", preloginUsername);
            }
        } catch (RuntimeException e) {
            log.error("Failed to create prelogin user: {}", e.getMessage(), e);
            // Don't fail startup if prelogin user creation fails - it might already exist
        }
    }
    
    /**
     * Creates a customer in both Keycloak and database if it doesn't exist.
     * 
     * @param email Customer email
     * @param firstName Customer first name
     * @param lastName Customer last name
     * @param phone Customer phone number
     * @param password Customer password
     */
    private void createCustomerIfNotExists(String email, String firstName, String lastName, String phone, String password) {
        if (customerReadMapper.findByEmail(email) == null) {
            String hashedPassword = passwordEncoder.hash(password);
            
            // Create user in Keycloak first
            String keycloakId = null;
            try {
                keycloakId = identityProviderService.createUser(email, firstName, lastName, password, UserType.CUSTOMER.name());
                log.info("Created user in Keycloak: {}", email);
            } catch (RuntimeException e) {
                log.error("Failed to create user in Keycloak: {}", email, e);
                // Continue with database creation even if Keycloak fails
            }
            
            Customer customer = new Customer();
            customer.setEmail(email);
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setPhone(phone);
            customer.setPasswordHash(hashedPassword);
            customer.setStatus(AccountStatus.ACTIVE);
            customer.setEmailVerified(true);
            customer.setPhoneVerified(true);
            customer.setKeycloakId(keycloakId);
            
            customerRepository.save(customer);
            log.info("Default customer created in DB: {}", email);
        } else {
            log.debug("Customer already exists: {}", email);
        }
    }
    
    /**
     * Creates an admin user in both Keycloak and database if it doesn't exist.
     * 
     * @param email Admin email
     * @param firstName Admin first name
     * @param lastName Admin last name
     * @param phone Admin phone number
     * @param password Admin password
     */
    private void createAdminUserIfNotExists(String email, String firstName, String lastName, String phone, String password) {
        if (customerReadMapper.findByEmail(email) == null) {
            String hashedPassword = passwordEncoder.hash(password);
            
            // Create admin user in Keycloak
            String keycloakId = null;
            try {
                keycloakId = identityProviderService.createUser(email, firstName, lastName, password, "ADMIN");
                log.info("Created admin user in Keycloak: {}", email);
            } catch (RuntimeException e) {
                log.error("Failed to create admin user in Keycloak: {}", email, e);
                // Continue with database creation even if Keycloak fails
            }
            
            Customer admin = new Customer();
            admin.setEmail(email);
            admin.setFirstName(firstName);
            admin.setLastName(lastName);
            admin.setPhone(phone);
            admin.setPasswordHash(hashedPassword);
            admin.setStatus(AccountStatus.ACTIVE);
            admin.setEmailVerified(true);
            admin.setPhoneVerified(true);
            admin.setKeycloakId(keycloakId);
            
            customerRepository.save(admin);
            log.info("Admin user created in DB: {}", email);
        } else {
            log.debug("Admin user already exists: {}", email);
        }
    }
}