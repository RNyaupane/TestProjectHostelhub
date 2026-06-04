package com.hostelhub.hostelhub.entities;

import com.hostelhub.hostelhub.enums.RoomStatus;
import com.hostelhub.hostelhub.enums.RoomType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Room Number is required")
    private String roomNumber;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Room Type is required")
    private RoomType type;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    @Column(columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "Floor is required")
    private String floor;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be greater than 0")
    private Integer capacity;

    private String size;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    private RoomStatus status;

    private Boolean attachedBathroom;

    //Multiple image paths
    @ElementCollection
    @CollectionTable(
            name = "room_images",
            joinColumns = @JoinColumn(name = "room_id")
    )
    @Column(name = "image_name")
    private List<String> images;

    //Constructor
    public Room() {
    }
}