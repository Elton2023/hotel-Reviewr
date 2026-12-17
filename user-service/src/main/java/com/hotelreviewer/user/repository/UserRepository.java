package com.hotelreviewer.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotelreviewer.user.entity.User;

public interface UserRepository extends JpaRepository<User, String> {
}
