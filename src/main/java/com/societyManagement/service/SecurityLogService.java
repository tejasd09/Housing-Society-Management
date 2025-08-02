package com.societyManagement.service;

import com.societyManagement.exception.ResourceNotFoundException;
import com.societyManagement.model.*;
import com.societyManagement.repository.FlatRepository;
import com.societyManagement.repository.SecurityLogRepository;
import com.societyManagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SecurityLogService {
    
    @Autowired
    private SecurityLogRepository securityLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlatRepository flatRepository;

    public void logVisit(VisitDto dto) {
        UserEntity user=userRepository.findById(dto.getUserId())
                .orElseThrow(()->new UsernameNotFoundException("User not found " + dto.getUserId()));

        Flat flat=flatRepository.findById(dto.getFlatId())
                .orElseThrow(()->new ResourceNotFoundException("Flat not found "+ dto.getFlatId()));

        // ✅ Validation: Check if user is actually staying in that flat
        if (flat.getOccupiedBy() == null) {
            throw new IllegalStateException("This flat is not occupied by any user.");
        }

        Long occupiedUserId = flat.getOccupiedBy().getId();

        if (occupiedUserId.equals(user.getId())) {
            throw new SecurityException("User does not reside in the specified flat.");
        }
        SecurityLog log=new SecurityLog();

        log.setFlat(flat);
        log.setUser(user);
        log.setTimestamp(LocalDateTime.now());
        log.setPurpose(dto.getPurpose());

        securityLogRepository.save(log);
    }

    public List<SecurityLogDto> getAllLogs()
    {
        return securityLogRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private SecurityLogDto mapToDto(SecurityLog securityLog) {
        SecurityLogDto dto=new SecurityLogDto();
        dto.setPurpose(securityLog.getPurpose());
        dto.setId(securityLog.getId());
        dto.setFlatNumber(securityLog.getFlat().getFlatNumber());
        dto.setTimestamp(securityLog.getTimestamp());
        dto.setUserName(securityLog.getUser().getUserName());

        return dto;
    }

    public List<SecurityLogDto> getLogsByFlat(Long flatId) {
        Flat flat=flatRepository.findById(flatId)
                .orElseThrow(()->new ResourceNotFoundException("Flat id not found " + flatId ));

        List<SecurityLog> list = securityLogRepository.findByFlat_Id(flatId);
        List<SecurityLogDto> dtoList=new ArrayList<>();

        for(SecurityLog log:list)
        {
            dtoList.add(mapToDto(log));
        }
        return dtoList;
    }
}
