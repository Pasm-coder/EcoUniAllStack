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
class CollectionPointServiceTest {

    @Mock CollectionPointRepository repository;
    @Mock ServiceSupport support;
    @InjectMocks CollectionPointService service;

    @Test
    void shouldRejectInvalidCoordinates() {
        assertThrows(BusinessException.class,
            () -> service.findNearby(150, -200, 10));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldDeactivateCollectionPoint() {
        RecyclingCompany company = new RecyclingCompany();
        company.setId(1L);

        CollectionPoint point = new CollectionPoint();
        point.setActive(true);

        when(support.ownedCompany(3L)).thenReturn(company);

        when(repository.findByIdAndCompanyIdAndActiveTrue(1L, 1L))
            .thenReturn(Optional.of(point));

        service.delete(1L, 3L);

        assertFalse(point.isActive());
        verify(repository).save(point);
        verify(repository, never()).delete(any(CollectionPoint.class));
    }

}
