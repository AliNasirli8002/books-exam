package com.example.booksexam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BooksExamApplication {

    public static void main(String[] args) {
        SpringApplication.run(BooksExamApplication.class, args);
    }
}