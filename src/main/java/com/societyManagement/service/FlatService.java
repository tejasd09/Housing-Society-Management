package com.societyManagement.service;

import com.societyManagement.exception.ResourceNotFoundException;
import com.societyManagement.model.*;
import com.societyManagement.repository.FlatRepository;

import com.societyManagement.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class FlatService{

   @Autowired
   private FlatRepository flatRepository;

   @Autowired
   private UserRepository userRepository;

   public ResponseEntity<?> createFlat(FlatDto dto) {
        Flat flat = new Flat();
        flat.setFlatNumber(dto.getFlatNumber());
        flat.setFloor(dto.getFloor());
        flat.setNumberOfResidents(dto.getNumberOfResidents());
        flat.setType(dto.getType());
        flat.setOccupied(dto.isOccupied());

        if (dto.isOccupied()) {
            if (dto.getOccupiedById() == null || dto.getOccupiedById() == 0) {
                return ResponseEntity.badRequest().body("User ID must be provided if flat is marked as occupied.");
            }

            Optional<UserEntity> userOpt = userRepository.findById(dto.getOccupiedById());
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found for the given ID.");
            }

            Optional<Flat> existingAssignment = flatRepository.findByOccupiedBy(userOpt.get());
            if (existingAssignment.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("This user is already assigned to another flat.");
            }

            flat.setOccupiedBy(userOpt.get());
        } else {
            flat.setOccupiedBy(null);
        }

        flatRepository.save(flat);
        return ResponseEntity.ok("Flat created successfully.");
    }


    public ResponseEntity<?> updateFlat(Long id, FlatDto updatedFlat) {
        Optional<Flat> flatOpt = flatRepository.findById(id);
        if (flatOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Flat not found for ID: " + id);
        }

        Flat flat = flatOpt.get();

        if (updatedFlat.isOccupied()) {
            if (updatedFlat.getOccupiedById() == null || updatedFlat.getOccupiedById() == 0) {
                return ResponseEntity.badRequest().body("User ID must be provided if flat is marked as occupied.");
            }

            Optional<UserEntity> userOpt = userRepository.findById(updatedFlat.getOccupiedById());
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found for the given ID.");
            }

            Optional<Flat> existingAssignment = flatRepository.findByOccupiedBy(userOpt.get());
            if (existingAssignment.isPresent() && !existingAssignment.get().getId().equals(id)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("This user is already assigned to another flat.");
            }

            flat.setOccupied(true);
            flat.setOccupiedBy(userOpt.get());
        } else {
            flat.setOccupied(false);
            flat.setOccupiedBy(null);
        }

        // Update other fields
        flat.setFlatNumber(updatedFlat.getFlatNumber());
        flat.setFloor(updatedFlat.getFloor());
        flat.setNumberOfResidents(updatedFlat.getNumberOfResidents());
        flat.setType(updatedFlat.getType());

        flatRepository.save(flat);
        return ResponseEntity.ok("Flat updated successfully.");

    }


    public void deleteFlat(Long id) {
        flatRepository.deleteById(id);
    }


    public FlatDisplayDto getFlatById(Long id) {
        Optional<Flat> optional=flatRepository.findById(id);
        if(!optional.isPresent())
        {
            System.out.println("Flat with id : " + id + " is not present");
            return null;
        }
        Flat flat=optional.get();
        return toDisplayDto(flat);
    }


    public List<FlatDisplayDto> getAllFlats() {

        List<Flat> flats=flatRepository.findAll();
        List<FlatDisplayDto> dtos = new ArrayList<>();

        for (Flat flat : flats) {

           FlatDisplayDto dto=toDisplayDto(flat);
           dtos.add(dto);
        }

        return dtos;
    }

    public List<Flat> getEmptyFlats()
    {
        List<Flat> emptyFlats=flatRepository.findAllByOccupiedFalse();
        return emptyFlats;
    }


    public static FlatDisplayDto toDisplayDto(Flat flat)
    {
        if(flat==null)
        {
            return null;
        }
        FlatDisplayDto flatDisplayDto=new FlatDisplayDto();

        flatDisplayDto.setId((flat.getId()));
        flatDisplayDto.setFlatNumber(flat.getFlatNumber());
        flatDisplayDto.setType(flat.getType());
        flatDisplayDto.setOccupied(flat.isOccupied());
        flatDisplayDto.setNumberOfResidents(flat.getNumberOfResidents());
        flatDisplayDto.setFloor(flat.getFloor());

        //for user
        UserEntity user=flat.getOccupiedBy();

        if(user!=null)
        {
            UserDisplayDTO userDisplayDTO=new UserDisplayDTO();

            userDisplayDTO.setId(user.getId());
            userDisplayDTO.setName(user.getName());
            userDisplayDTO.setEmail(user.getEmail());
            userDisplayDTO.setUsername(user.getUserName());

            flatDisplayDto.setDisplayDTO(userDisplayDTO);
        }else{
            flatDisplayDto.setDisplayDTO(null);
        }

        return flatDisplayDto;
    }


    public void assignFlatToUser(Long flatId, Long userId) {
            log.info("Assigning flat {} to user {}", flatId, userId);

            Flat flat = flatRepository.findById(flatId)
                    .orElseThrow(() -> new ResourceNotFoundException("Flat not found with id: " + flatId));

            if (flat.isOccupied()) {
                throw new IllegalStateException("Flat is already occupied");
            }

            UserEntity userEntity= userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

            if (!userEntity.getRole().equalsIgnoreCase("ROLE_RESIDENT")) {
                throw new IllegalArgumentException("User is not a resident");
            }

            flat.setOccupied(true);
            flat.setOccupiedBy(userEntity);


            flatRepository.save(flat);


            log.info("Flat {} assigned to user {}", flatId, userId);
        }


    public void vacateFlat(Long flatId) {
            log.info("Vacating flat with id {}", flatId);

            Flat flat = flatRepository.findById(flatId)
                    .orElseThrow(() -> new ResourceNotFoundException("Flat not found with id: " + flatId));

            if (!flat.isOccupied()) {
                throw new IllegalStateException("Flat is already vacant");
            }

            UserEntity userEntity = flat.getOccupiedBy();

            flat.setOccupied(false);
            flat.setOccupiedBy(null);

            flatRepository.save(flat);

            log.info("Flat {} successfully vacated", flatId);
        }
    }




