package com.b2.service;

import com.b2.dto.ArtworkDTO;
import com.b2.entity.Account;
import com.b2.entity.Artwork;
import com.b2.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;

    public List<ArtworkDTO> getArtworks() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        Account account = (Account) authentication.getPrincipal();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        List<Artwork> artworks = artworkRepository.findAll();

        if (isAdmin) {
            return artworks.stream()
                    .map(this::toDto)
                    .toList();
        }

        return artworks.stream()
                .filter(artwork ->
                        artwork.isPublished()
                                ||
                                artwork.getOwner()
                                        .getId()
                                        .equals(account.getId())
                )
                .map(this::toDto)
                .toList();
    }

    private ArtworkDTO toDto(Artwork artwork) {
        return new ArtworkDTO(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getDescription(),
                artwork.isPublished()
        );
    }
}

