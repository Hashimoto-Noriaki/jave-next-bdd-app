package com.example.matching.presentation;

import com.example.matching.application.MatchingService;
import com.example.matching.presentation.api.MatchingApi;
import com.example.matching.presentation.dto.CandidateResponse;
import com.example.matching.presentation.dto.LikeResponse;
import com.example.matching.presentation.dto.MatchResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MatchingController implements MatchingApi {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @Override
    public ResponseEntity<LikeResponse> sendLike(Long targetUserId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(matchingService.sendLike(email, targetUserId));
    }

    @Override
    public ResponseEntity<List<MatchResponse>> getMatches() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(matchingService.getMatches(email));
    }

    @Override
    public ResponseEntity<List<CandidateResponse>> getCandidates() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(matchingService.getCandidates(email));
    }
}
