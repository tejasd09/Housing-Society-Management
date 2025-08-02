package com.societyManagement.service;

import com.societyManagement.exception.ResourceNotFoundException;
import com.societyManagement.model.Feedback;
import com.societyManagement.model.FeedbackDto;
import com.societyManagement.model.FeedbackSubmitDto;
import com.societyManagement.model.UserEntity;
import com.societyManagement.repository.FeedbackRepository;
import com.societyManagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    public void submitFeedback(FeedbackSubmitDto dto) {
        //this is ensure that no any user can give feedback on behalf of other

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName(); // Get logged-in user's username

        UserEntity user = userRepository.findByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        Feedback feedback = new Feedback();
        feedback.setType(dto.getType());
        feedback.setDescription(dto.getDescription());
        feedback.setUser(user); // ✅ Securely assign the logged-in user
        feedback.setCreatedDate(LocalDateTime.now());

        feedbackRepository.save(feedback);
    }

    public List<FeedbackDto> getAllFeedbacks() {
         List<Feedback> feedbacks= feedbackRepository.findAll();
         List<FeedbackDto> answer=new ArrayList<>();
         for(Feedback f1:feedbacks)
         {
             answer.add(mapToFeedbackDto(f1));
         }
         return answer;

    }

    private FeedbackDto mapToFeedbackDto(Feedback f1) {
        FeedbackDto feedbackDto=new FeedbackDto();
        feedbackDto.setUserId(f1.getUser().getId());
        feedbackDto.setDescription(f1.getDescription());
        feedbackDto.setCreatedDate(f1.getCreatedDate());
        feedbackDto.setType(f1.getType());
        feedbackDto.setId(f1.getId());

        return feedbackDto;

    }

    public List<FeedbackDto> getFeedbackByUser(Long userId) {
        UserEntity user=userRepository.findById(userId)
                .orElseThrow(()-> new UsernameNotFoundException("User not found " + userId));

        return feedbackRepository.findByUser_Id(userId)//gets feedback
                .stream() //converts to stram
                .map(this::mapToFeedbackDto) // maps this feedback with the function that maps it to feedbackDto
                .collect(Collectors.toList()); //collects and return list<feedbackDto>
    }

    public void deleteFeedback(Long id) {
        Optional byId = feedbackRepository.findById(id);
        if(!byId.isPresent())
        {
            throw new ResourceNotFoundException("Feedback not found");
        }
        feedbackRepository.deleteById(id);
    }
}
