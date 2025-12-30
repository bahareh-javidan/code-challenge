package com.example.demo.service;


import com.example.demo.dto.CreateMessageRequestDTO;
import com.example.demo.dto.MessageResponseDTO;

public interface MessageService {

    MessageResponseDTO createMessage(CreateMessageRequestDTO request);

    MessageResponseDTO getMessage(Long id);

}
