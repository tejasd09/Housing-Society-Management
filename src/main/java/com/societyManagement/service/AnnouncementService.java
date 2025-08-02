package com.societyManagement.service;

import com.societyManagement.exception.ResourceNotFoundException;
import com.societyManagement.model.Announcement;
import com.societyManagement.model.AnnouncementDto;
import com.societyManagement.model.UserEntity;
import com.societyManagement.repository.AnnouncementRepository;
import com.societyManagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private UserRepository userRepository;

    public AnnouncementDto createAnnouncement(String message, String name) {
        UserEntity user=userRepository.findByUserName(name)
                .orElseThrow(()->new UsernameNotFoundException("User not found: " + name));

        if(!user.getRole().equalsIgnoreCase("ROLE_ADMIN"))
        {
            throw new SecurityException("Only admins are allowed to create announcement");
        }
        Announcement announcement=new Announcement();
        announcement.setMessage(message);
        announcement.setCreatedBy(user);
        announcement.setCreatedDate(LocalDateTime.now());

        Announcement saved=announcementRepository.save(announcement);
        return mapToDto(saved);

    }

    public List<AnnouncementDto> getAllAnnouncements() {
        List<AnnouncementDto> dtos=new ArrayList<>();
        List<Announcement> announcements=announcementRepository.findAllByOrderByCreatedDateDesc();
        for(Announcement announcement: announcements)
        {
            dtos.add(mapToDto(announcement));
        }
        return dtos;
    }

    private AnnouncementDto mapToDto(Announcement announcement) {
       AnnouncementDto dto=new AnnouncementDto();

        dto.setMessage(announcement.getMessage());
        dto.setCreatedDate(announcement.getCreatedDate());
        dto.setId(announcement.getId());
        dto.setCreatedByUsername(announcement.getCreatedBy().getUserName());

        return dto;
    }

    public void deleteAnnouncement(Long id, String name) {
        UserEntity user = userRepository.findByUserName(name)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + name));

        if (!user.getRole().equalsIgnoreCase("ROLE_ADMIN")) {
            throw new SecurityException("Only admin can delete announcements");
        }
        Announcement toDelete=announcementRepository.findById(id)
                        .orElseThrow(()->new ResourceNotFoundException("Announcement not found"));
        announcementRepository.deleteById(id);
    }
}
