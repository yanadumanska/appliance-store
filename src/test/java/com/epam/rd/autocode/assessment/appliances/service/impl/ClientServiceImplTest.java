package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client testClient;

    @BeforeEach
    void setUp() {
        testClient = new Client();
        testClient.setId(1L);
        testClient.setEmail("test@example.com");
        testClient.setName("Test User");
        testClient.setRole(Role.ROLE_CLIENT);
    }

    @Test
    void findById_ShouldReturnClient_WhenClientExists() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));

        Client found = clientService.findById(1L);

        assertNotNull(found);
        assertEquals(testClient.getEmail(), found.getEmail());
        verify(clientRepository, times(1)).findById(1L);
    }

    @Test
    void delete_ShouldCallRepositoriesDelete() {
        clientService.delete(1L);

        verify(clientRepository, times(1)).deleteById(1L);
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void save_ShouldSaveNewClient() {
        when(userRepository.findByEmail(testClient.getEmail())).thenReturn(Optional.empty());
        when(userRepository.save(any(Client.class))).thenReturn(testClient);
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        Client saved = clientService.save(testClient);

        assertNotNull(saved);
        verify(userRepository).save(any(Client.class));
        verify(clientRepository).save(any(Client.class));
    }
}
