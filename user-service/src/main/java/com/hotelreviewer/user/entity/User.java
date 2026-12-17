package com.hotelreviewer.user.entity;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import com.hotelreviewer.user.payload.Rating;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

	@Id
	private String id;

	@NotBlank
	private String name;

	@NotBlank
	@Email
	private String email;

	private String about;

	/** Filled in from the Rating and Hotel services; not stored in this service's database. */
	@Transient
	@Builder.Default
	private List<Rating> ratings = new ArrayList<>();
}
