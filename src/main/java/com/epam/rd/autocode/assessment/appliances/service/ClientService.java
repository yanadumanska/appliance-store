package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.dto.ClientUpdateDTO;
import java.util.List;

public interface ClientService {
    List<Client> findAll();
    Client findById(Long id);
    Client save(Client client);
    Client update(Long id, Client client);
    void delete(Long id);
    void updateClientProfile(String email, ClientUpdateDTO dto);
    Client findByEmail(String email);
}
