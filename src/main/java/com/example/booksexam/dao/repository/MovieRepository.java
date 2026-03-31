package com.example.booksexam.dao.repository;

import com.example.booksexam.dao.entity.MovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

    List<MovieEntity> findAllByOrderByCreatedAtDesc();

    List<MovieEntity> findByAvailableSeatsGreaterThan(int count);
}