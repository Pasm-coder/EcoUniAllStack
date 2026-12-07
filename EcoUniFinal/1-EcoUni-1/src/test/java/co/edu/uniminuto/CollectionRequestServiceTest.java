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
class CollectionRequestServiceTest {

    @Mock CollectionRequestRepository repository;
    @Mock RequestMaterialRepository requestMaterials;
    @Mock CompanyMaterialRepository companyMaterials;
    @Mock CollectionPointRepository points;
    @Mock ServiceSupport support;
    @Mock EntityManager em;
    @InjectMocks CollectionRequestService service;

    @Test
    void shouldAcceptPendingRequest() {
        RecyclingCompany company = new RecyclingCompany();
        company.setId(1L);

        CollectionRequest request = new CollectionRequest();
        request.setCompany(company);
        request.setStatus(RequestStatus.PENDING);

        when(support.ownedCompany(3L)).thenReturn(company);

        when(em.find(CollectionRequest.class, 1L,
            LockModeType.PESSIMISTIC_WRITE)).thenReturn(request);

        when(repository.save(request)).thenReturn(request);

        LocalDateTime date = LocalDateTime.now().plusDays(1);

        CollectionRequest result = service.updateStatus(
            1L, 3L,
            new RequestStatusUpdate(
                RequestStatus.ACCEPTED, date, null)
        );

        assertEquals(RequestStatus.ACCEPTED, result.getStatus());
        assertEquals(date, result.getScheduledAt());
    }

    @Test
    void shouldRequireRejectionReason() {
        RecyclingCompany company = new RecyclingCompany();
        company.setId(1L);

        CollectionRequest request = new CollectionRequest();
        request.setCompany(company);
        request.setStatus(RequestStatus.PENDING);

        when(support.ownedCompany(3L)).thenReturn(company);

        when(em.find(CollectionRequest.class, 1L,
            LockModeType.PESSIMISTIC_WRITE)).thenReturn(request);

        assertThrows(BusinessException.class,
            () -> service.updateStatus(1L, 3L,
                new RequestStatusUpdate(
                    RequestStatus.REJECTED, null, "")));

        assertEquals(RequestStatus.PENDING, request.getStatus());
        verify(repository, never()).save(any(CollectionRequest.class));
    }

}
