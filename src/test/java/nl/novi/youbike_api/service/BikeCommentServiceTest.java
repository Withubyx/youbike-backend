package nl.novi.youbike_api.service;

import nl.novi.youbike_api.exception.ResourceNotFoundException;
import nl.novi.youbike_api.model.*;
import nl.novi.youbike_api.service.helper.AuthorizationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import nl.novi.youbike_api.dto.BikeCommentRequestDTO;
import nl.novi.youbike_api.dto.BikeCommentResponseDTO;
import nl.novi.youbike_api.model.enums.BikeType;
import nl.novi.youbike_api.model.enums.CountryCode;
import nl.novi.youbike_api.model.value_object.CityCountryLocation;
import nl.novi.youbike_api.repository.BikeCommentRepository;
import nl.novi.youbike_api.repository.BikeRepository;
import nl.novi.youbike_api.repository.CyclistRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BikeCommentServiceTest {

    @Mock
    private BikeCommentRepository bikeCommentRepos;

    @Mock
    private BikeRepository bikeRepos;

    @Mock
    private CyclistRepository cyclistRepos;

    @Mock
    private AuthorizationHelper authorizationHelper;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private BikeCommentService bikeCommentService;

    private User user;
    private Cyclist owner;
    private Cyclist author;
    private Bike bike;
    private BikeComment bikeComment1;
    private BikeComment bikeComment2;

    @BeforeEach
    void setUp() {
        user = new User("test@test.com");
        owner = new Cyclist("Ab", new CityCountryLocation("Amsterdam", CountryCode.NL));
        owner.setId(1);
        author = new Cyclist("Bo", new CityCountryLocation("Brussel", CountryCode.BE));
        author.setId(2);
        bike = new Bike(BikeType.RACE, "Trek", "Madone", owner, new BikeImage("bike.jpg"));
        bike.setId(3);
        bikeComment1 = new BikeComment("Nice bike!", author, bike);
        bikeComment1.setId(4L);
        bikeComment2 = new BikeComment("Awesome bike!", author, bike);
        bikeComment2.setId(5L);
        owner.addBike(bike);
        bike.addComment(bikeComment1);
        bike.addComment(bikeComment2);
    }

    @Test
    void createBikeComment_savesBikeComment_returnsDTO() {
        // Arrange
        BikeCommentRequestDTO create = new BikeCommentRequestDTO();
        create.setComment("Great bike!");
        when(authorizationHelper.getUser(userDetails)).thenReturn(user);
        when(authorizationHelper.getCyclist(user)).thenReturn(author);
        when(bikeRepos.findById(bike.getId())).thenReturn(Optional.of(bike));

        // Act
        BikeCommentResponseDTO dto = bikeCommentService.createBikeComment(bike.getId(), create, userDetails);

        // Assert
        List<BikeComment> comments = bike.getComments();
        BikeComment createdComment = comments.getLast();
        assertEquals(3, comments.size());
        assertEquals(create.getComment(), createdComment.getComment());

        assertEquals(bike.getId(), dto.getBikeId());
        assertEquals(create.getComment(), dto.getComment());
        assertEquals(author.getId(), dto.getAuthorId());
        assertEquals(author.getName(), dto.getAuthorName());
    }

    @Test
    void updateBikeComment_updatesBikeComment_returnsDTO() {
        // Arrange
        BikeCommentRequestDTO update = new BikeCommentRequestDTO();
        update.setComment("Stunning bike!");
        when(bikeCommentRepos.findById(bikeComment1.getId())).thenReturn(Optional.of(bikeComment1));

        // Act
        BikeCommentResponseDTO dto = bikeCommentService.updateBikeComment(bikeComment1.getId(), update, userDetails);

        // Assert
        List<BikeComment> comments = bike.getComments();
        BikeComment afterUpdate = comments.getFirst();
        assertEquals(2, comments.size());
        assertEquals(update.getComment(), afterUpdate.getComment());

        assertEquals(bikeComment1.getId(), dto.getId());
        assertEquals(bike.getId(), dto.getBikeId());
        assertEquals(update.getComment(), dto.getComment());
        assertEquals(author.getId(), dto.getAuthorId());
        assertEquals(author.getName(), dto.getAuthorName());
    }

    @Test
    void getBikeComment_returnsDTO() {
        // Arrange
        when(bikeCommentRepos.findById(bikeComment2.getId())).thenReturn(Optional.of(bikeComment2));

        // Act
        BikeCommentResponseDTO dto = bikeCommentService.getBikeComment(bikeComment2.getId());

        // Assert
        assertEquals(bikeComment2.getId(), dto.getId());
        assertEquals(bike.getId(), dto.getBikeId());
        assertEquals(bikeComment2.getComment(), dto.getComment());
        assertEquals(author.getId(), dto.getAuthorId());
        assertEquals(author.getName(), dto.getAuthorName());
    }

    @Test
    void getAllBikeComments_returnsDTOs() {
        // Arrange
        List<BikeComment> comments = new ArrayList<>();
        comments.add(bikeComment1);
        comments.add(bikeComment2);
        when(bikeCommentRepos.findAll()).thenReturn(comments);

        // Act
        List<BikeCommentResponseDTO> dtos = bikeCommentService.getAllBikeComments();

        // Assert
        assertEquals(2, dtos.size());

        assertEquals(bikeComment1.getId(), dtos.get(0).getId());
        assertEquals(bike.getId(), dtos.get(0).getBikeId());
        assertEquals(bikeComment1.getComment(), dtos.get(0).getComment());
        assertEquals(author.getId(), dtos.get(0).getAuthorId());
        assertEquals(author.getName(), dtos.get(0).getAuthorName());

        assertEquals(bikeComment2.getId(), dtos.get(1).getId());
        assertEquals(bike.getId(), dtos.get(1).getBikeId());
        assertEquals(bikeComment2.getComment(), dtos.get(1).getComment());
        assertEquals(author.getId(), dtos.get(1).getAuthorId());
        assertEquals(author.getName(), dtos.get(1).getAuthorName());
    }

    @Test
    void getAllBikeCommentsByAuthor_returnsDTOs() {
        // Arrange
        List<BikeComment> comments = new ArrayList<>();
        comments.add(bikeComment2);
        comments.add(bikeComment1);
        when(cyclistRepos.findById(author.getId())).thenReturn(Optional.of(author));
        when(bikeCommentRepos.findByAuthor_IdOrderByCreatedDateTimeAsc(author.getId())).thenReturn(comments);

        // Act
        List<BikeCommentResponseDTO> dtos = bikeCommentService.getAllBikeCommentsByAuthor(author.getId());

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeComment2.getId(), dtos.get(0).getId());
        assertEquals(bikeComment1.getId(), dtos.get(1).getId());

        assertEquals(bike.getId(), dtos.get(0).getBikeId());
        assertEquals(bikeComment2.getComment(), dtos.get(0).getComment());
        assertEquals(author.getId(), dtos.get(0).getAuthorId());
        assertEquals(author.getName(), dtos.get(0).getAuthorName());
        assertEquals(bike.getId(), dtos.get(1).getBikeId());
        assertEquals(bikeComment1.getComment(), dtos.get(1).getComment());
        assertEquals(author.getId(), dtos.get(1).getAuthorId());
        assertEquals(author.getName(), dtos.get(1).getAuthorName());
    }

    @Test
    void getAllBikeCommentsByBike_returnsDTOs() {
        // Arrange
        List<BikeComment> comments = new ArrayList<>();
        comments.add(bikeComment2);
        comments.add(bikeComment1);
        when(bikeRepos.findById(bike.getId())).thenReturn(Optional.of(bike));
        when(bikeCommentRepos.findByBike_IdOrderByCreatedDateTimeAsc(bike.getId())).thenReturn(comments);

        // Act
        List<BikeCommentResponseDTO> dtos = bikeCommentService.getAllBikeCommentsByBike(bike.getId());

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeComment2.getId(), dtos.get(0).getId());
        assertEquals(bikeComment1.getId(), dtos.get(1).getId());

        assertEquals(bike.getId(), dtos.get(0).getBikeId());
        assertEquals(bikeComment2.getComment(), dtos.get(0).getComment());
        assertEquals(author.getId(), dtos.get(0).getAuthorId());
        assertEquals(author.getName(), dtos.get(0).getAuthorName());
        assertEquals(bike.getId(), dtos.get(1).getBikeId());
        assertEquals(bikeComment1.getComment(), dtos.get(1).getComment());
        assertEquals(author.getId(), dtos.get(1).getAuthorId());
        assertEquals(author.getName(), dtos.get(1).getAuthorName());
    }

    @Test
    void deleteBikeComment_deletesBikeComment() {
        // Arrange
        when(bikeCommentRepos.findById(bikeComment1.getId())).thenReturn(Optional.of(bikeComment1));

        // Act
        bikeCommentService.deleteBikeComment(bikeComment1.getId(), userDetails);

        // Assert
        verify(bikeCommentRepos).findById(bikeComment1.getId());
        verify(bikeCommentRepos).delete(bikeComment1);
    }

    @Test
    void returnBikeRideResponseDTO_returnsDTOWithAuthorNull() {
        // Arrange
        bikeComment1.setAuthor(null);
        when(bikeCommentRepos.findById(bikeComment1.getId())).thenReturn(Optional.of(bikeComment1));

        // Act
        BikeCommentResponseDTO dto = bikeCommentService.getBikeComment(bikeComment1.getId());

        // Assert
        assertNull(dto.getAuthorId());
        assertNull(dto.getAuthorName());
    }

    @Test
    void getBikeByBikeId_throwsException() {
        // Arrange
        when(bikeRepos.findById(bike.getId())).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> bikeCommentService.getAllBikeCommentsByBike(bike.getId()));

        // Assert
        assertEquals("Bike " + bike.getId() + " does not exist.", exception.getMessage());
    }

    @Test
    void getAuthorByAuthorId_throwsException() {
        // Arrange
        when(cyclistRepos.findById(author.getId())).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> bikeCommentService.getAllBikeCommentsByAuthor(author.getId()));

        // Assert
        assertEquals("Author who is cyclist " + author.getId() + " does not exist.", exception.getMessage());
    }

    @Test
    void getBikeCommentByBikeCommentId_throwsException() {
        // Arrange
        when(bikeCommentRepos.findById(bikeComment1.getId())).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> bikeCommentService.getBikeComment(bikeComment1.getId()));

        // Assert
        assertEquals("Bike comment " + bikeComment1.getId() + " does not exist.", exception.getMessage());
    }
}