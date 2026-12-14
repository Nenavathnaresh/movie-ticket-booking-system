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
		System.out.println("Naresh");

		Movie avengersMovie = new Movie("Avengers",180,"English","Action");
		Movie batmanMovie = new Movie("Batman",160,"English","Action");

		Theatre venkateshwara = new Theatre("Venkateshwara","Amangal","Salarpur");
		Screen screen1 = new Screen("S1", ScreenType.TWO_D,venkateshwara);

		Show avengers = new Show(avengersMovie,screen1, LocalDateTime.of(2026, 12, 12, 10, 0));
		Show batman = new Show(batmanMovie,screen1,LocalDateTime.of(2026, 12, 12, 12, 30));

		System.out.println(avengers.getMovie().getTitle());
		System.out.println(batman.getMovie().getTitle());
	}

}
