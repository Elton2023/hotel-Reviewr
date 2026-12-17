package com.hotelreviewer.rating.entity;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document("ratings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rating {

	@Id
	private String ratingId;

	@NotBlank
	private String userId;

	@NotBlank
	private String hotelId;

	@Min(1)
	@Max(5)
	private int rating;

	private String feedback;
}
