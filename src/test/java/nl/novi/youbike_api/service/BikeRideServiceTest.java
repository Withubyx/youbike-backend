package nl.novi.youbike_api.service;

import nl.novi.youbike_api.dto.value_object.AddressLocationDTO;
import nl.novi.youbike_api.exception.ResourceNotFoundException;
import nl.novi.youbike_api.model.value_object.AddressLocation;
import nl.novi.youbike_api.model.value_object.CityCountryLocation;
import nl.novi.youbike_api.repository.BikeRideOrganizerRepository;
import nl.novi.youbike_api.service.helper.AuthorizationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import nl.novi.youbike_api.dto.BikeRideRequestDTO;
import nl.novi.youbike_api.dto.BikeRideResponseDTO;
import nl.novi.youbike_api.model.BikeRide;
import nl.novi.youbike_api.model.Cyclist;
import nl.novi.youbike_api.model.enums.CountryCode;
import nl.novi.youbike_api.model.enums.SpeedType;
import nl.novi.youbike_api.model.enums.SurfaceType;
import nl.novi.youbike_api.repository.BikeRideRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BikeRideServiceTest {

    @Mock
    private BikeRideRepository bikeRideRepos;

    @Mock
    private BikeRideOrganizerRepository bikeRideOrganizerRepos;

    @Mock
    private UserDetails userDetails;

    @Mock
    private AuthorizationHelper authorizationHelper;

    @InjectMocks
    private BikeRideService bikeRideService;

    private Cyclist cyclist;
    private BikeRide bikeRide1;
    private BikeRide bikeRide2;
    private BikeRideRequestDTO requestDto;

    @BeforeEach
    void setUp() {
        cyclist = new Cyclist("Ab", new CityCountryLocation("Amsterdam", CountryCode.NL));
        cyclist.setId(1);
        LocalDateTime localDateTime1 = LocalDateTime.of(2040, 1, 1, 10, 0);
        AddressLocation addressLocation1 = new AddressLocation("PC Hoofdstraat", "1", "Amsterdam", CountryCode.NL);
        bikeRide1 = new BikeRide("Morning ride", localDateTime1, 90, SpeedType.KMH_30, addressLocation1, cyclist);
        bikeRide1.setDescription("Long Ride around ijsselmeer");
        bikeRide1.addSurfaceType(SurfaceType.PAVED);
        bikeRide1.addSurfaceType(SurfaceType.GRAVEL);
        bikeRide1.setId(3L);
        LocalDateTime localDateTime2 = LocalDateTime.of(2040, 2, 1, 18, 0);
        AddressLocation addressLocation2 = new AddressLocation("Frietstraat", "11", "Brussel", CountryCode.BE);
        bikeRide2 = new BikeRide("Evening ride", localDateTime2, 180, SpeedType.KMH_35, addressLocation2, cyclist);
        bikeRide2.setDescription("Let the sun go down on us");
        bikeRide2.addSurfaceType(SurfaceType.COBBLESTONES);
        bikeRide2.addSurfaceType(SurfaceType.SAND);
        bikeRide2.setId(4L);
        AddressLocationDTO locationDto = new AddressLocationDTO();
        locationDto.setStreet("Vismarkt");
        locationDto.setHouseNumber("111");
        locationDto.setCity("Utrecht");
        locationDto.setCountryCode(CountryCode.NL);
        requestDto = new BikeRideRequestDTO();
        requestDto.setTitle("Social ride");
        requestDto.setDistance(45);
        requestDto.setSpeed(SpeedType.KMH_25);
        requestDto.setSurfaceTypes(Set.of(SurfaceType.PAVED, SurfaceType.ROCKY));
        requestDto.setDescription("Nice social ride");
        requestDto.setStartDateTime(LocalDateTime.of(2040, 3, 1, 12, 0));
        requestDto.setAddressLocation(locationDto);
    }

    @Test
    void createBikeRide_returnsDTO() {
        // Arrange
        when(authorizationHelper.getBikeRideOrganizer(userDetails)).thenReturn(cyclist);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.of(cyclist));

        // Act
        BikeRideResponseDTO dto = bikeRideService.createBikeRide(requestDto, userDetails);

        // Assert
        assertEquals(requestDto.getTitle(), dto.getTitle());
        assertEquals(requestDto.getDistance(), dto.getDistance());
        assertEquals(requestDto.getSpeed(), dto.getSpeed());
        assertEquals(requestDto.getSurfaceTypes(), dto.getSurfaceTypes());
        assertEquals(requestDto.getDescription(), dto.getDescription());
        assertEquals(requestDto.getStartDateTime(), dto.getStartDateTime());
        assertEquals(cyclist.getId(), dto.getOrganizerId());
        assertEquals(cyclist.getName(), dto.getOrganizerName());
    }

    @Test
    void updateBikeRide_updatesBikeRide_returnsDTO() {
        // Arrange
        when(bikeRideRepos.findById(bikeRide1.getId())).thenReturn(Optional.of(bikeRide1));

        // Act
        BikeRideResponseDTO dto = bikeRideService.updateBikeRide(bikeRide1.getId(), requestDto, userDetails);

        // Assert
        assertEquals(requestDto.getTitle(), bikeRide1.getTitle());
        assertEquals(requestDto.getDistance(), bikeRide1.getDistance());
        assertEquals(requestDto.getSpeed(), bikeRide1.getSpeed());
        assertEquals(requestDto.getSurfaceTypes(), bikeRide1.getSurfaceTypes());
        assertEquals(requestDto.getDescription(), bikeRide1.getDescription());
        assertEquals(requestDto.getStartDateTime(), bikeRide1.getStartDateTime());
        assertEquals(requestDto.getAddressLocation().getStreet(), bikeRide1.getAddressLocation().getStreet());
        assertEquals(requestDto.getAddressLocation().getHouseNumber(), bikeRide1.getAddressLocation().getHouseNumber());
        assertEquals(requestDto.getAddressLocation().getCity(), bikeRide1.getAddressLocation().getCity());
        assertEquals(requestDto.getAddressLocation().getCountryCode(), bikeRide1.getAddressLocation().getCountryCode());

        assertEquals(bikeRide1.getId(), dto.getId());
        assertEquals(requestDto.getTitle(), dto.getTitle());
        assertEquals(requestDto.getDistance(), dto.getDistance());
        assertEquals(requestDto.getSpeed(), dto.getSpeed());
        assertEquals(requestDto.getSurfaceTypes(), dto.getSurfaceTypes());
        assertEquals(requestDto.getDescription(), dto.getDescription());
        assertEquals(requestDto.getStartDateTime(), dto.getStartDateTime());
        assertEquals(cyclist.getId(), dto.getOrganizerId());
        assertEquals(cyclist.getName(), dto.getOrganizerName());
    }

    @Test
    void getBikeRide_returnsDTO() {
        // Arrange
        when(bikeRideRepos.findById(bikeRide1.getId())).thenReturn(Optional.of(bikeRide1));

        // Act
        BikeRideResponseDTO dto = bikeRideService.getBikeRide(bikeRide1.getId());

        // Assert
        assertEquals(bikeRide1.getId(), dto.getId());
        assertEquals(bikeRide1.getTitle(), dto.getTitle());
        assertEquals(bikeRide1.getDistance(), dto.getDistance());
        assertEquals(bikeRide1.getSpeed(), dto.getSpeed());
        assertEquals(bikeRide1.getSurfaceTypes(), dto.getSurfaceTypes());
        assertEquals(bikeRide1.getDescription(), dto.getDescription());
        assertEquals(bikeRide1.getStartDateTime(), dto.getStartDateTime());
        assertEquals(cyclist.getId(), dto.getOrganizerId());
        assertEquals(cyclist.getName(), dto.getOrganizerName());
    }

    @Test
    void getAllBikeRides_ByOrganizerIdOrderStartDateTimeAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.of(cyclist));
        when(bikeRideRepos.findAllByOrganizer_IdOrderByStartDateTimeAsc(cyclist.getId())).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrganizerIdOrderStartDateTimeAscending(cyclist.getId());

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrganizerIdOrderCityAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.of(cyclist));
        when(bikeRideRepos.findAllByOrganizer_IdOrderByAddressLocationCityAsc(cyclist.getId())).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrganizerIdOrderCityAscending(cyclist.getId());

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrganizerIdOrderDistanceAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.of(cyclist));
        when(bikeRideRepos.findAllByOrganizer_IdOrderByDistanceAsc(cyclist.getId())).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrganizerIdOrderDistanceAscending(cyclist.getId());

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrganizerIdOrderSpeedAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.of(cyclist));
        when(bikeRideRepos.findAllByOrganizer_IdOrderBySpeedAsc(cyclist.getId())).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrganizerIdOrderSpeedAscending(cyclist.getId());

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrderStartDateTimeAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideRepos.findAllByOrderByStartDateTimeAsc()).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrderStartDateTimeAscending();

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrderCityAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideRepos.findAllByOrderByAddressLocationCityAsc()).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrderCityAscending();

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrderDistanceAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideRepos.findAllByOrderByDistanceAsc()).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrderDistanceAscending();

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void getAllBikeRides_ByOrderSpeedAscending_returnsDTOsAscending() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideRepos.findAllByOrderBySpeedAsc()).thenReturn(bikeRides);

        // Act
        List<BikeRideResponseDTO> dtos = bikeRideService.getAllBikeRidesByOrderSpeedAscending();

        // Assert
        assertEquals(2, dtos.size());
        assertEquals(bikeRide1.getId(), dtos.getFirst().getId());
        assertEquals(bikeRide2.getId(), dtos.getLast().getId());
    }

    @Test
    void deleteBikeRide_deletesBikeRide() {
        // Arrange
        when(bikeRideRepos.findById(bikeRide1.getId())).thenReturn(Optional.of(bikeRide1));

        // Act
        bikeRideService.deleteBikeRide(bikeRide1.getId(), userDetails);

        // Assert
        verify(bikeRideRepos).findById(bikeRide1.getId());
        verify(bikeRideRepos).delete(bikeRide1);
    }

    @Test
    void setOrganizerIdNullIfBikeRideOrganizerIsDeleted_setsOrganizersNull() {
        // Arrange
        List<BikeRide> bikeRides = new ArrayList<>();
        bikeRides.add(bikeRide1);
        bikeRides.add(bikeRide2);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.of(cyclist));
        when(bikeRideRepos.findAllByOrganizer_Id(cyclist.getId())).thenReturn(bikeRides);

        // Act
        bikeRideService.setOrganizerIdNullIfBikeRideOrganizerIsDeleted(cyclist.getId());

        // Assert
        assertNull(bikeRide1.getOrganizer());
        assertNull(bikeRide2.getOrganizer());
    }

    @Test
    void returnBikeRideResponseDTOWhenOrganizerIsNull_returnsDTO() {
        // Arrange
        bikeRide1.setOrganizer(null);
        when(bikeRideRepos.findById(bikeRide1.getId())).thenReturn(Optional.of(bikeRide1));

        // Act
        BikeRideResponseDTO dto = bikeRideService.getBikeRide(bikeRide1.getId());

        // Assert
        assertNull(dto.getOrganizerId());
        assertNull(dto.getOrganizerName());
    }

    @Test
    void getBikeRideByBikeRideId_throwsException() {
        // Arrange
        when(bikeRideRepos.findById(bikeRide1.getId())).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> bikeRideService.getBikeRide(bikeRide1.getId()));

        // Assert
        assertEquals("Bike ride " + bikeRide1.getId() + " does not exist.", exception.getMessage());
    }

    @Test
    void getBikeRideOrganizerByOrganizerId_throwsException() {
        // Arrange
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> bikeRideService.getAllBikeRidesByOrganizerIdOrderStartDateTimeAscending(cyclist.getId()));

        // Assert
        assertEquals("Bike ride organizer " + cyclist.getId() + " does not exist.", exception.getMessage());
    }

    @Test
    void createBikeRideWithNonExistentBikeRideOrganizerId_throwsException() {
        // Arrange
        when(authorizationHelper.getBikeRideOrganizer(userDetails)).thenReturn(cyclist);
        when(bikeRideOrganizerRepos.findById(cyclist.getId())).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> bikeRideService.createBikeRide(requestDto, userDetails));

        // Assert
        assertEquals("Bike ride organizer " + cyclist.getId() + " does not exist.", exception.getMessage());
    }
}
