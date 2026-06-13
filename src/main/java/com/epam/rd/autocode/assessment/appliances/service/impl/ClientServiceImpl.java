package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    @Override
    public Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
    }

    @Override
    @Transactional
    public Client save(Client client) {
        if (client.getName() == null || client.getName().isBlank()) {
            client.setName("Client");
        }
        if (client.getEmail() == null || client.getEmail().isBlank()) {
            client.setEmail("client" + System.currentTimeMillis() + "@store.com");
        }
        if (client.getPassword() == null || client.getPassword().isBlank()) {
            client.setPassword("password123");
        }

        client.setPassword(passwordEncoder.encode(client.getPassword()));
        client.setRole(User.Role.ROLE_CLIENT);

        return clientRepository.save(client);
    }

    @Override
    @Transactional
    public Client update(Long id, Client updatedClient) {
        Client existingClient = findById(id);
        existingClient.setCard(updatedClient.getCard());
        existingClient.setName(updatedClient.getName());
        existingClient.setEmail(updatedClient.getEmail());

        if (updatedClient.getPassword() != null && !updatedClient.getPassword().isBlank()) {
            existingClient.setPassword(passwordEncoder.encode(updatedClient.getPassword()));
        }

        return clientRepository.save(existingClient);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        clientRepository.deleteById(id);
    }
}
