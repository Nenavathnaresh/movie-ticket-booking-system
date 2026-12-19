package com.moviebooking;

import com.moviebooking.domain.enums.ScreenType;
import com.moviebooking.domain.model.Movie;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.Theatre;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.LocalDateTime;

@SpringBootApplication
@EnableScheduling
public class MovieTicketBookingSystemApplication {

	public static void main(String[] args) {

		SpringApplication.run(MovieTicketBookingSystemApplication.class, args);

	}

}
