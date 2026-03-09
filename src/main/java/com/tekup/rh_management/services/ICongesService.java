package com.tekup.rh_management.services;

import com.tekup.rh_management.dto.CongeRequest;
import com.tekup.rh_management.dto.CongeResponse;
import com.tekup.rh_management.dto.CongeValidationRequest;
import com.tekup.rh_management.entities.User;

import java.util.List;

public interface ICongesService {

    CongeResponse createCongeRequest(CongeRequest request, User employee);

    List<CongeResponse> getCongesByEmployee(User employee);

    List<CongeResponse> getPendingCongesForManager();

    List<CongeResponse> getPendingCongesForRH();

    CongeResponse validateByManager(Long congeId, CongeValidationRequest validation, User manager);

    CongeResponse validateByRH(Long congeId, CongeValidationRequest validation, User rh);

    CongeResponse getCongeById(Long id);

    List<CongeResponse> getAllConges();
}
