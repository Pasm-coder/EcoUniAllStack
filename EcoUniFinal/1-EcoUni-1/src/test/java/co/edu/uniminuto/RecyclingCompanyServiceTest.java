package co.edu.uniminuto;

import co.edu.uniminuto.entity.*;
import co.edu.uniminuto.dao.*;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.*;
import co.edu.uniminuto.service.*;
import co.edu.uniminuto.security.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class RecyclingCompanyServiceTest {

    @Mock RecyclingCompanyRepository repository;
    @Mock UserRepository users;
    @Mock CompanyMaterialRepository companyMaterials;
    @Mock ServiceSupport support;
    @InjectMocks RecyclingCompanyService service;

    @Test
    void shouldApprovePendingCompany() {
        User admin = new User();
        RecyclingCompany company = new RecyclingCompany();
        company.setStatus(CompanyStatus.PENDING);

        when(support.requireRole(2L, "ADMIN"))
            .thenReturn(admin);

        when(support.company(1L)).thenReturn(company);
        when(repository.save(company)).thenReturn(company);

        RecyclingCompany result = service.validate(
            1L, 2L,
            new CompanyValidationRequest(CompanyStatus.APPROVED)
        );

        assertEquals(CompanyStatus.APPROVED, result.getStatus());
        assertEquals(admin, result.getValidatedBy());
        assertNotNull(result.getValidatedAt());
    }

    @Test
    void shouldRejectPreviouslyValidatedCompany() {
        RecyclingCompany company = new RecyclingCompany();
        company.setStatus(CompanyStatus.APPROVED);

        when(support.company(1L)).thenReturn(company);

        assertThrows(BusinessException.class,
            () -> service.validate(1L, 2L,
                new CompanyValidationRequest(
                    CompanyStatus.REJECTED)));

        verify(repository, never()).save(any(RecyclingCompany.class));
    }

}
