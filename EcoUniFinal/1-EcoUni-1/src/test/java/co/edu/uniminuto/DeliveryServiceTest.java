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
class DeliveryServiceTest {

    @Mock DeliveryRepository repository;
    @Mock DeliveryDetailRepository details;
    @Mock CollectionRequestRepository requests;
    @Mock RequestMaterialRepository requestMaterials;
    @Mock CollectionPointRepository points;
    @Mock CompanyMaterialRepository companyMaterials;
    @Mock ServiceSupport support;
    @Mock EntityManager em;
    @InjectMocks DeliveryService service;

    @Test
    void shouldCalculateDeliveryPoints() {
        RecyclingCompany company = new RecyclingCompany();
        company.setId(1L);

        User user = new User();
        user.setId(1L);

        CollectionPoint point = new CollectionPoint();
        point.setId(1L);
        point.setActive(true);

        MaterialType plastic = new MaterialType();
        plastic.setId(1L);
        plastic.setPointsPerKg(new BigDecimal("10"));

        MaterialType paper = new MaterialType();
        paper.setId(2L);
        paper.setPointsPerKg(new BigDecimal("5"));

        when(support.ownedCompany(3L)).thenReturn(company);
        when(support.requireRole(1L, "USER")).thenReturn(user);

        when(points.findByIdAndCompanyIdAndActiveTrue(1L, 1L))
            .thenReturn(Optional.of(point));

        when(support.material(1L)).thenReturn(plastic);
        when(support.material(2L)).thenReturn(paper);

        when(companyMaterials.existsByCompanyIdAndMaterialId(1L, 1L))
            .thenReturn(true);

        when(companyMaterials.existsByCompanyIdAndMaterialId(1L, 2L))
            .thenReturn(true);

        DeliveryRequest dto = new DeliveryRequest(
            1L, null, 1L, "Prueba",
            List.of(
                new DeliveryItemRequest(1L, new BigDecimal("5")),
                new DeliveryItemRequest(2L, new BigDecimal("3"))
            )
        );

        BigDecimal result = service.preview(3L, dto);

        assertEquals(0, new BigDecimal("65").compareTo(result));

        verifyNoInteractions(repository, details);
    }

}
