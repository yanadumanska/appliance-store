package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientUpdateDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<Client> findAll() {
        log.debug("Fetching all clients");
        List<User> users = userRepository.findByRole(Role.ROLE_CLIENT);
        List<Client> clients = new ArrayList<>();

        for (User user : users) {
            Client client = clientRepository.findById(user.getId()).orElse(null);
            if (client == null) {
                client = new Client();
                client.setId(user.getId());
                client.setEmail(user.getEmail());
                client.setName(user.getName());
                client.setPassword(user.getPassword());
                client.setRole(user.getRole());
                client.setCard("N/A");
            }
            clients.add(client);
        }
        return clients;
    }

    @Override
    public Client findById(Long id) {
        log.debug("Fetching client by id: {}", id);
        Client client = clientRepository.findById(id).orElse(null);
        if (client == null) {
            User user = userRepository.findById(id).orElse(null);
            if (user != null && user.getRole() == Role.ROLE_CLIENT) {
                client = new Client();
                client.setId(user.getId());
                client.setEmail(user.getEmail());
                client.setName(user.getName());
                client.setPassword(user.getPassword());
                client.setRole(user.getRole());
                client.setCard("N/A");
            }
        }
        return client;
    }

    @Override
    @Transactional
    public Client save(Client client) {
        log.info("Saving client: {}", client.getEmail());
        if (client.getRole() == null) {
            client.setRole(Role.ROLE_CLIENT);
        }

        User existingUser = userRepository.findByEmail(client.getEmail()).orElse(null);
        if (existingUser != null) {
            existingUser.setName(client.getName());
            existingUser.setPassword(client.getPassword());
            userRepository.save(existingUser);

            Client existingClient = clientRepository.findById(existingUser.getId()).orElse(null);
            if (existingClient == null) {
                existingClient = new Client();
                existingClient.setId(existingUser.getId());
                existingClient.setEmail(existingUser.getEmail());
                existingClient.setName(existingUser.getName());
                existingClient.setPassword(existingUser.getPassword());
                existingClient.setRole(existingUser.getRole());
            }
            existingClient.setCard(client.getCard());
            return clientRepository.save(existingClient);
        } else {
            User savedUser = userRepository.save(client);
            client.setId(savedUser.getId());
            return clientRepository.save(client);
        }
    }

    @Override
    @Transactional
    public Client update(Long id, Client client) {
        log.info("Updating client with id: {}", id);

        Client existingClient = clientRepository.findById(id).orElse(null);

        if (existingClient == null) {
            User user = userRepository.findById(id).orElse(null);
            if (user != null && user.getRole() == Role.ROLE_CLIENT) {
                existingClient = new Client();
                existingClient.setId(user.getId());
                existingClient.setEmail(user.getEmail());
                existingClient.setName(user.getName());
                existingClient.setPassword(user.getPassword());
                existingClient.setRole(user.getRole());
                existingClient.setCard(client.getCard() != null ? client.getCard() : "N/A");
                return clientRepository.save(existingClient);
            } else {
                throw new RuntimeException("Client not found with id: " + id);
            }
        }

        existingClient.setName(client.getName());
        existingClient.setCard(client.getCard());

        return clientRepository.save(existingClient);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting client with id: {}", id);
        clientRepository.deleteById(id);
        userRepository.deleteById(id);
    }

    @Override
    public Client findByEmail(String email) {
        log.debug("Fetching client by email: {}", email);

        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && user.getRole() == Role.ROLE_CLIENT) {
            Client client = clientRepository.findById(user.getId()).orElse(null);
            if (client == null) {

                client = new Client();
                client.setId(user.getId());
                client.setEmail(user.getEmail());
                client.setName(user.getName());
                client.setPassword(user.getPassword());
                client.setRole(user.getRole());
                client.setCard("N/A");
                clientRepository.save(client);
                log.info("Auto-created client record for: {}", email);
            }
            return client;
        }
        return null;
    }

    @Override
    @Transactional
    public void updateClientProfile(String email, ClientUpdateDTO dto) {
        Client client = findByEmail(email);
        if (client != null) {
            client.setName(dto.getName());
            client.setCard(dto.getCard());

            if (dto.getNewPassword() != null && !dto.getNewPassword().isEmpty()) {
                if (dto.getNewPassword().equals(dto.getConfirmPassword())) {
                    client.setPassword(passwordEncoder.encode(dto.getNewPassword()));
                }
            }
            clientRepository.save(client);

            User user = userRepository.findByEmail(email).orElseThrow();
            user.setName(dto.getName());
            user.setPassword(client.getPassword());
            userRepository.save(user);
        }
    }
}
